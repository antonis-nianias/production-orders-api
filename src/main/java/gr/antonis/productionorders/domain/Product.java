package gr.antonis.productionorders.domain;
import jakarta.persistence.*;import java.math.BigDecimal;import java.time.Instant;
@Entity @Table(name="products")
public class Product{
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=50) private String sku;
 @Column(nullable=false,length=150) private String name;
 @Column(length=500) private String description;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal unitPrice;
 @Column(nullable=false) private int availableStock;
 @Column(nullable=false) private int reservedStock;
 @Column(nullable=false) private boolean active=true;
 @Version private long version;
 @Column(nullable=false,updatable=false) private Instant createdAt;
 @Column(nullable=false) private Instant updatedAt;
 protected Product(){}
 public Product(String sku,String name,String d,BigDecimal p,int stock){this.sku=sku;this.name=name;description=d;unitPrice=p;availableStock=stock;}
 @PrePersist void onCreate(){createdAt=updatedAt=Instant.now();}
 @PreUpdate void onUpdate(){updatedAt=Instant.now();}
 public void update(String n,String d,BigDecimal p){name=n;description=d;unitPrice=p;}
 public void deactivate(){active=false;}
 public void adjustAvailable(int delta){availableStock+=delta;}
 public void reserve(int q){availableStock-=q;reservedStock+=q;}
 public void release(int q){reservedStock-=q;availableStock+=q;}
 public void consumeReserved(int q){reservedStock-=q;}
 public Long getId(){return id;} public String getSku(){return sku;} public String getName(){return name;}
 public String getDescription(){return description;} public BigDecimal getUnitPrice(){return unitPrice;}
 public int getAvailableStock(){return availableStock;} public int getReservedStock(){return reservedStock;}
 public boolean isActive(){return active;} public long getVersion(){return version;}
 public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}
