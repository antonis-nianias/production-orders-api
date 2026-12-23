package gr.antonis.productionorders.domain;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.*;import java.util.*;
@Entity @Table(name="production_orders")
public class ProductionOrder{
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=30) private String orderNumber;
 @Column(nullable=false,length=180) private String title;
 @Column(nullable=false,length=150) private String customerName;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=25) private OrderStatus status=OrderStatus.DRAFT;
 @Enumerated(EnumType.STRING) @Column(length=25) private OrderStatus holdFromStatus;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=15) private Priority priority;
 @Column(nullable=false) private LocalDate dueDate;
 @Column(length=1000) private String notes;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal totalAmount=BigDecimal.ZERO;
 @Column(nullable=false,length=50) private String createdBy;
 @Column(length=50) private String assignedTo;
 @Version private long version;
 @Column(nullable=false,updatable=false) private Instant createdAt;
 @Column(nullable=false) private Instant updatedAt;
 @OneToMany(mappedBy="order",cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.LAZY)
 private List<ProductionOrderItem> items=new ArrayList<>();
 protected ProductionOrder(){}
 public ProductionOrder(String n,String t,String c,Priority p,LocalDate d,String notes,String by,String assigned){
  orderNumber=n;title=t;customerName=c;priority=p;dueDate=d;this.notes=notes;createdBy=by;assignedTo=assigned;}
 @PrePersist void onCreate(){createdAt=updatedAt=Instant.now();}
 @PreUpdate void onUpdate(){updatedAt=Instant.now();}
 public void addItem(ProductionOrderItem i){items.add(i);recalculateTotal();}
 public void replaceItems(List<ProductionOrderItem> newItems){items.clear();items.addAll(newItems);recalculateTotal();}
 public void update(String t,String c,Priority p,LocalDate d,String n,String a){title=t;customerName=c;priority=p;dueDate=d;notes=n;assignedTo=a;}
 public void recalculateTotal(){totalAmount=items.stream().map(ProductionOrderItem::lineTotal).reduce(BigDecimal.ZERO,BigDecimal::add);}
 public void setStatus(OrderStatus s){status=s;}
 public void setHoldFromStatus(OrderStatus s){holdFromStatus=s;}
 public Long getId(){return id;} public String getOrderNumber(){return orderNumber;} public String getTitle(){return title;}
 public String getCustomerName(){return customerName;} public OrderStatus getStatus(){return status;}
 public OrderStatus getHoldFromStatus(){return holdFromStatus;} public Priority getPriority(){return priority;}
 public LocalDate getDueDate(){return dueDate;} public String getNotes(){return notes;}
 public BigDecimal getTotalAmount(){return totalAmount;} public String getCreatedBy(){return createdBy;}
 public String getAssignedTo(){return assignedTo;} public long getVersion(){return version;}
 public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
 public List<ProductionOrderItem> getItems(){return Collections.unmodifiableList(items);}
}
