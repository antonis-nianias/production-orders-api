package gr.antonis.productionorders.repository;
import gr.antonis.productionorders.domain.OrderStatusHistory;import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;
public interface HistoryRepository extends JpaRepository<OrderStatusHistory,Long>{List<OrderStatusHistory> findByOrderIdOrderByChangedAtAsc(Long id);}
