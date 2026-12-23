package gr.antonis.productionorders.repository;
import gr.antonis.productionorders.domain.*;import org.springframework.data.jpa.repository.*;import java.time.LocalDate;
public interface OrderRepository extends JpaRepository<ProductionOrder,Long>,JpaSpecificationExecutor<ProductionOrder>{
 long countByStatus(OrderStatus s);
 long countByDueDateBeforeAndStatusNotIn(LocalDate d,java.util.Collection<OrderStatus> s);}
