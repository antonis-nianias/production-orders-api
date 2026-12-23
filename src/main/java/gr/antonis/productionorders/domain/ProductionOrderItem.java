package gr.antonis.productionorders.domain;
import jakarta.persistence.*;import java.math.BigDecimal;
@Entity @Table(name="production_order_items",uniqueConstraints=@UniqueConstraint(columnNames={"order_id","product_id"}))
public class ProductionOrderItem{
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="order_id",nullable=false) private ProductionOrder order;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="product_id",nullable=false) private Product product;
 @Column(nullable=false) private int quantity;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal unitPrice;
 protected ProductionOrderItem(){}
 public ProductionOrderItem(ProductionOrder o,Product p,int q){order=o;product=p;quantity=q;unitPrice=p.getUnitPrice();}
 public BigDecimal lineTotal(){return unitPrice.multiply(BigDecimal.valueOf(quantity));}
 public Long getId(){return id;} public ProductionOrder getOrder(){return order;} public Product getProduct(){return product;}
 public int getQuantity(){return quantity;} public BigDecimal getUnitPrice(){return unitPrice;}
}
