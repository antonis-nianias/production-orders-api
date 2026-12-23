package gr.antonis.productionorders.domain;
import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="order_status_history")
public class OrderStatusHistory{
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="order_id",nullable=false) private ProductionOrder order;
 @Enumerated(EnumType.STRING) @Column(length=25) private OrderStatus fromStatus;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=25) private OrderStatus toStatus;
 @Column(nullable=false,length=50) private String changedBy;
 @Column(length=500) private String reason;
 @Column(nullable=false,updatable=false) private Instant changedAt;
 protected OrderStatusHistory(){}
 public OrderStatusHistory(ProductionOrder o,OrderStatus f,OrderStatus t,String by,String r){order=o;fromStatus=f;toStatus=t;changedBy=by;reason=r;}
 @PrePersist void onCreate(){changedAt=Instant.now();}
 public Long getId(){return id;} public OrderStatus getFromStatus(){return fromStatus;}
 public OrderStatus getToStatus(){return toStatus;} public String getChangedBy(){return changedBy;}
 public String getReason(){return reason;} public Instant getChangedAt(){return changedAt;}
}
