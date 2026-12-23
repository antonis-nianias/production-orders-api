package gr.antonis.productionorders.web;
import gr.antonis.productionorders.domain.*;import gr.antonis.productionorders.service.OrderService;import gr.antonis.productionorders.web.Dtos.*;
import jakarta.validation.Valid;import org.springframework.data.domain.*;import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/orders")
public class OrderController{
 private final OrderService service;public OrderController(OrderService s){service=s;}
 @GetMapping PageResponse<OrderResponse> search(@RequestParam(required=false) OrderStatus status,
  @RequestParam(required=false) Priority priority,@RequestParam(required=false) String q,
  @RequestParam(defaultValue="false") boolean overdueOnly,@RequestParam(defaultValue="0") int page,
  @RequestParam(defaultValue="20") int size){
  return service.search(status,priority,q,overdueOnly,PageRequest.of(page,Math.min(size,100),Sort.by(Sort.Direction.DESC,"createdAt")));}
 @GetMapping("/{id}") OrderResponse get(@PathVariable Long id){return service.get(id);}
 @GetMapping("/{id}/history") List<HistoryResponse> history(@PathVariable Long id){return service.history(id);}
 @PostMapping @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
 ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest r,Authentication a){
  return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r,a.getName()));}
 @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
 OrderResponse update(@PathVariable Long id,@Valid @RequestBody OrderRequest r){return service.update(id,r);}
 @PostMapping("/{id}/transitions") @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
 OrderResponse transition(@PathVariable Long id,@Valid @RequestBody TransitionRequest r,Authentication a){
  return service.transition(id,r,a.getName());}
 @DeleteMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','MANAGER')") @ResponseStatus(HttpStatus.NO_CONTENT)
 void delete(@PathVariable Long id){service.delete(id);}
}
