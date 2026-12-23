package gr.antonis.productionorders.web;
import gr.antonis.productionorders.service.ProductService;import gr.antonis.productionorders.web.Dtos.*;
import jakarta.validation.Valid;import org.springframework.data.domain.*;import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/products")
public class ProductController{
 private final ProductService service;public ProductController(ProductService s){service=s;}
 @GetMapping PageResponse<ProductResponse> search(@RequestParam(required=false) String q,
  @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
  return service.search(q,PageRequest.of(page,Math.min(size,100),Sort.by("name")));}
 @GetMapping("/{id}") ProductResponse get(@PathVariable Long id){return service.get(id);}
 @PostMapping @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
 ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
 @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
 ProductResponse update(@PathVariable Long id,@Valid @RequestBody ProductUpdateRequest r){return service.update(id,r);}
 @PostMapping("/{id}/stock-adjustments") @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
 ProductResponse adjust(@PathVariable Long id,@Valid @RequestBody StockAdjustmentRequest r){return service.adjustStock(id,r);}
 @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT)
 void deactivate(@PathVariable Long id){service.deactivate(id);}
}
