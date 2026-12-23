package gr.antonis.productionorders.repository;
import gr.antonis.productionorders.domain.Product;import org.springframework.data.domain.*;import org.springframework.data.jpa.repository.*;import java.math.BigDecimal;import java.util.Optional;
public interface ProductRepository extends JpaRepository<Product,Long>{
 boolean existsBySkuIgnoreCase(String sku);
 Page<Product> findByActiveTrueAndNameContainingIgnoreCaseOrActiveTrueAndSkuContainingIgnoreCase(String n,String s,Pageable p);
 long countByActiveTrueAndAvailableStockLessThan(int threshold);
 @Query("select coalesce(sum(p.availableStock*p.unitPrice),0) from Product p where p.active=true") BigDecimal inventoryValue();
}
