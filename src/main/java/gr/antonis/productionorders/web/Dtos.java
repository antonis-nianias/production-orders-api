package gr.antonis.productionorders.web;
import gr.antonis.productionorders.domain.*;import jakarta.validation.constraints.*;
import java.math.BigDecimal;import java.time.*;import java.util.List;
public final class Dtos{
 private Dtos(){}
 public record RegisterRequest(@NotBlank @Size(min=3,max=50) String username,@Email @NotBlank String email,
  @NotBlank @Size(min=8,max=100) String password){}
 public record LoginRequest(@NotBlank String username,@NotBlank String password){}
 public record AuthResponse(String token,String username,String role){}
 public record UserResponse(Long id,String username,String email,String role){}
 public record ProductRequest(@NotBlank @Size(max=50) String sku,@NotBlank @Size(max=150) String name,
  @Size(max=500) String description,@NotNull @DecimalMin("0.00") BigDecimal unitPrice,@Min(0) int initialStock){}
 public record ProductUpdateRequest(@NotBlank @Size(max=150) String name,@Size(max=500) String description,
  @NotNull @DecimalMin("0.00") BigDecimal unitPrice){}
 public record StockAdjustmentRequest(int delta,@NotBlank @Size(max=300) String reason){}
 public record ProductResponse(Long id,String sku,String name,String description,BigDecimal unitPrice,
  int availableStock,int reservedStock,boolean active,long version){}
 public record OrderItemRequest(@NotNull Long productId,@Min(1) int quantity){}
 public record OrderRequest(@NotBlank @Size(max=180) String title,@NotBlank @Size(max=150) String customerName,
  @NotNull Priority priority,@NotNull @FutureOrPresent LocalDate dueDate,@Size(max=1000) String notes,
  @Size(max=50) String assignedTo,@NotEmpty List<OrderItemRequest> items){}
 public record TransitionRequest(@NotNull OrderStatus targetStatus,@Size(max=500) String reason){}
 public record OrderItemResponse(Long productId,String sku,String productName,int quantity,BigDecimal unitPrice,BigDecimal lineTotal){}
 public record OrderResponse(Long id,String orderNumber,String title,String customerName,OrderStatus status,
  Priority priority,LocalDate dueDate,String notes,BigDecimal totalAmount,String createdBy,String assignedTo,
  List<OrderItemResponse> items,Instant createdAt,Instant updatedAt,long version){}
 public record HistoryResponse(Long id,OrderStatus fromStatus,OrderStatus toStatus,String changedBy,String reason,Instant changedAt){}
 public record PageResponse<T>(List<T> content,int page,int size,long totalElements,int totalPages){}
 public record DashboardResponse(long totalOrders,java.util.Map<OrderStatus,Long> ordersByStatus,long overdueOrders,
  long lowStockProducts,BigDecimal inventoryValue){}
}
