package gr.antonis.productionorders.domain;
import org.junit.jupiter.api.Test;import static org.assertj.core.api.Assertions.assertThat;
class OrderStatusTest{
 @Test void happyPathTransitionsAreAllowed(){
  assertThat(OrderStatus.DRAFT.canTransitionTo(OrderStatus.CONFIRMED)).isTrue();
  assertThat(OrderStatus.CONFIRMED.canTransitionTo(OrderStatus.IN_PRODUCTION)).isTrue();
  assertThat(OrderStatus.IN_PRODUCTION.canTransitionTo(OrderStatus.QUALITY_CHECK)).isTrue();
  assertThat(OrderStatus.QUALITY_CHECK.canTransitionTo(OrderStatus.COMPLETED)).isTrue();}
 @Test void skippingStagesAndLeavingTerminalStatesAreRejected(){
  assertThat(OrderStatus.DRAFT.canTransitionTo(OrderStatus.COMPLETED)).isFalse();
  assertThat(OrderStatus.COMPLETED.canTransitionTo(OrderStatus.IN_PRODUCTION)).isFalse();
  assertThat(OrderStatus.CANCELLED.canTransitionTo(OrderStatus.DRAFT)).isFalse();}
 @Test void qualityCheckCanSendOrderBackForRework(){
  assertThat(OrderStatus.QUALITY_CHECK.canTransitionTo(OrderStatus.IN_PRODUCTION)).isTrue();}
}
