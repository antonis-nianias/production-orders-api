package gr.antonis.productionorders.service;
import gr.antonis.productionorders.domain.*;import gr.antonis.productionorders.repository.*;
import gr.antonis.productionorders.web.Dtos.*;import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.time.*;import java.util.*;import java.util.stream.Collectors;
@Service
public class OrderService{
 private final OrderRepository orders;private final ProductRepository products;private final HistoryRepository history;
 public OrderService(OrderRepository o,ProductRepository p,HistoryRepository h){orders=o;products=p;history=h;}
 @Transactional public OrderResponse create(OrderRequest r,String username){
  ProductionOrder order=new ProductionOrder(generateNumber(),r.title(),r.customerName(),r.priority(),r.dueDate(),r.notes(),username,r.assignedTo());
  buildItems(order,r.items()).forEach(order::addItem);
  ProductionOrder saved=orders.save(order);
  history.save(new OrderStatusHistory(saved,null,OrderStatus.DRAFT,username,"Order created"));
  return toResponse(saved);}
 @Transactional(readOnly=true) public PageResponse<OrderResponse> search(OrderStatus status,Priority priority,String q,boolean overdueOnly,Pageable pageable){
  Specification<ProductionOrder> spec=(root,query,cb)->{
   List<Predicate> ps=new ArrayList<>();
   if(status!=null) ps.add(cb.equal(root.get("status"),status));
   if(priority!=null) ps.add(cb.equal(root.get("priority"),priority));
   if(q!=null&&!q.isBlank()){String like="%"+q.toLowerCase()+"%";
    ps.add(cb.or(cb.like(cb.lower(root.get("title")),like),cb.like(cb.lower(root.get("customerName")),like),cb.like(cb.lower(root.get("orderNumber")),like)));}
   if(overdueOnly){ps.add(cb.lessThan(root.get("dueDate"),LocalDate.now()));
    ps.add(cb.not(root.get("status").in(OrderStatus.COMPLETED,OrderStatus.CANCELLED)));}
   return cb.and(ps.toArray(Predicate[]::new));};
  Page<ProductionOrder> page=orders.findAll(spec,pageable);
  return new PageResponse<>(page.getContent().stream().map(this::toResponse).toList(),page.getNumber(),page.getSize(),page.getTotalElements(),page.getTotalPages());}
 @Transactional(readOnly=true) public OrderResponse get(Long id){return toResponse(find(id));}
 @Transactional public OrderResponse update(Long id,OrderRequest r){
  ProductionOrder o=find(id); requireDraft(o,"edited");
  o.update(r.title(),r.customerName(),r.priority(),r.dueDate(),r.notes(),r.assignedTo());
  o.replaceItems(buildItems(o,r.items())); return toResponse(o);}
 @Transactional public void delete(Long id){ProductionOrder o=find(id);requireDraft(o,"deleted");
  history.deleteAll(history.findByOrderIdOrderByChangedAtAsc(id));orders.delete(o);}
 @Transactional public OrderResponse transition(Long id,TransitionRequest r,String username){
  ProductionOrder o=find(id);OrderStatus from=o.getStatus();OrderStatus target=r.targetStatus();
  boolean resume=from==OrderStatus.ON_HOLD&&target==o.getHoldFromStatus();
  if(!resume&&!from.canTransitionTo(target))
   throw ApiExceptions.unprocessable("Transition "+from+" -> "+target+" is not allowed");
  if(target==OrderStatus.CONFIRMED) reserveStock(o);
  if(target==OrderStatus.COMPLETED) o.getItems().forEach(i->i.getProduct().consumeReserved(i.getQuantity()));
  if(target==OrderStatus.CANCELLED&&from.hasReservedStock()) o.getItems().forEach(i->i.getProduct().release(i.getQuantity()));
  if(target==OrderStatus.ON_HOLD) o.setHoldFromStatus(from);
  if(resume) o.setHoldFromStatus(null);
  o.setStatus(target);
  history.save(new OrderStatusHistory(o,from,target,username,r.reason()));
  return toResponse(o);}
 @Transactional(readOnly=true) public List<HistoryResponse> history(Long id){find(id);
  return history.findByOrderIdOrderByChangedAtAsc(id).stream().map(h->new HistoryResponse(h.getId(),h.getFromStatus(),h.getToStatus(),h.getChangedBy(),h.getReason(),h.getChangedAt())).toList();}
 @Transactional(readOnly=true) public DashboardResponse dashboard(){
  Map<OrderStatus,Long> byStatus=new EnumMap<>(OrderStatus.class);
  Arrays.stream(OrderStatus.values()).forEach(s->byStatus.put(s,orders.countByStatus(s)));
  long overdue=orders.countByDueDateBeforeAndStatusNotIn(LocalDate.now(),List.of(OrderStatus.COMPLETED,OrderStatus.CANCELLED));
  return new DashboardResponse(orders.count(),byStatus,overdue,products.countByActiveTrueAndAvailableStockLessThan(10),products.inventoryValue());}
 private List<ProductionOrderItem> buildItems(ProductionOrder order,List<OrderItemRequest> requests){
  Map<Long,Integer> merged=requests.stream().collect(Collectors.toMap(OrderItemRequest::productId,OrderItemRequest::quantity,Integer::sum,LinkedHashMap::new));
  return merged.entrySet().stream().map(e->{Product p=products.findById(e.getKey())
   .orElseThrow(()->ApiExceptions.notFound("Product "+e.getKey()));
   if(!p.isActive()) throw ApiExceptions.unprocessable("Product is inactive: "+p.getSku());
   return new ProductionOrderItem(order,p,e.getValue());}).toList();}
 private void reserveStock(ProductionOrder o){
  for(ProductionOrderItem i:o.getItems())
   if(i.getProduct().getAvailableStock()<i.getQuantity())
    throw ApiExceptions.unprocessable("Insufficient stock for "+i.getProduct().getSku()+": available "+i.getProduct().getAvailableStock()+", required "+i.getQuantity());
  o.getItems().forEach(i->i.getProduct().reserve(i.getQuantity()));}
 private void requireDraft(ProductionOrder o,String action){
  if(o.getStatus()!=OrderStatus.DRAFT) throw ApiExceptions.conflict("Only DRAFT orders can be "+action);}
 private ProductionOrder find(Long id){return orders.findById(id).orElseThrow(()->ApiExceptions.notFound("Order "+id));}
 private String generateNumber(){return "PO-"+LocalDate.now().toString().replace("-","")+"-"+UUID.randomUUID().toString().substring(0,6).toUpperCase();}
 public OrderResponse toResponse(ProductionOrder o){return new OrderResponse(o.getId(),o.getOrderNumber(),o.getTitle(),o.getCustomerName(),
  o.getStatus(),o.getPriority(),o.getDueDate(),o.getNotes(),o.getTotalAmount(),o.getCreatedBy(),o.getAssignedTo(),
  o.getItems().stream().map(i->new OrderItemResponse(i.getProduct().getId(),i.getProduct().getSku(),i.getProduct().getName(),i.getQuantity(),i.getUnitPrice(),i.lineTotal())).toList(),
  o.getCreatedAt(),o.getUpdatedAt(),o.getVersion());}
}
