package gr.antonis.productionorders.domain;
import java.util.*;
public enum OrderStatus{
 DRAFT,CONFIRMED,IN_PRODUCTION,QUALITY_CHECK,ON_HOLD,COMPLETED,CANCELLED;
 private static final Map<OrderStatus,Set<OrderStatus>> ALLOWED=Map.of(
  DRAFT,Set.of(CONFIRMED,CANCELLED),
  CONFIRMED,Set.of(IN_PRODUCTION,ON_HOLD,CANCELLED),
  IN_PRODUCTION,Set.of(QUALITY_CHECK,ON_HOLD,CANCELLED),
  QUALITY_CHECK,Set.of(COMPLETED,IN_PRODUCTION,ON_HOLD),
  ON_HOLD,Set.of(CANCELLED),
  COMPLETED,Set.of(), CANCELLED,Set.of());
 public boolean canTransitionTo(OrderStatus target){return ALLOWED.get(this).contains(target);}
 public boolean isTerminal(){return this==COMPLETED||this==CANCELLED;}
 public boolean hasReservedStock(){return this==CONFIRMED||this==IN_PRODUCTION||this==QUALITY_CHECK||this==ON_HOLD;}
}
