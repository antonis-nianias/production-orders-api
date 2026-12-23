package gr.antonis.productionorders.service;
import gr.antonis.productionorders.domain.Product;import gr.antonis.productionorders.repository.ProductRepository;
import gr.antonis.productionorders.web.Dtos.*;import org.springframework.data.domain.*;import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class ProductService{
 private final ProductRepository repo; public ProductService(ProductRepository r){repo=r;}
 @Transactional public ProductResponse create(ProductRequest r){
  if(repo.existsBySkuIgnoreCase(r.sku())) throw ApiExceptions.conflict("SKU already exists: "+r.sku());
  return toResponse(repo.save(new Product(r.sku().toUpperCase(),r.name(),r.description(),r.unitPrice(),r.initialStock())));}
 @Transactional(readOnly=true) public PageResponse<ProductResponse> search(String q,Pageable pageable){
  String term=q==null?"":q.trim();
  Page<Product> page=repo.findByActiveTrueAndNameContainingIgnoreCaseOrActiveTrueAndSkuContainingIgnoreCase(term,term,pageable);
  return new PageResponse<>(page.getContent().stream().map(this::toResponse).toList(),page.getNumber(),page.getSize(),page.getTotalElements(),page.getTotalPages());}
 @Transactional(readOnly=true) public ProductResponse get(Long id){return toResponse(find(id));}
 @Transactional public ProductResponse update(Long id,ProductUpdateRequest r){Product p=find(id);p.update(r.name(),r.description(),r.unitPrice());return toResponse(p);}
 @Transactional public ProductResponse adjustStock(Long id,StockAdjustmentRequest r){
  Product p=find(id); if(p.getAvailableStock()+r.delta()<0) throw ApiExceptions.unprocessable("Stock cannot become negative");
  p.adjustAvailable(r.delta()); return toResponse(p);}
 @Transactional public void deactivate(Long id){Product p=find(id);
  if(p.getReservedStock()>0) throw ApiExceptions.conflict("Product has reserved stock and cannot be deactivated"); p.deactivate();}
 Product find(Long id){return repo.findById(id).orElseThrow(()->ApiExceptions.notFound("Product "+id));}
 public ProductResponse toResponse(Product p){return new ProductResponse(p.getId(),p.getSku(),p.getName(),p.getDescription(),
  p.getUnitPrice(),p.getAvailableStock(),p.getReservedStock(),p.isActive(),p.getVersion());}
}
