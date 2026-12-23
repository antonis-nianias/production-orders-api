package gr.antonis.productionorders.security;
import gr.antonis.productionorders.domain.*;import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
class JwtServiceTest{
 @Test void generatedTokenContainsUsername(){
  JwtService jwt=new JwtService("a-test-secret-that-is-at-least-32-bytes-long",60);
  String token=jwt.generate(new AppUser("antonis","a@example.com","hash",Role.ADMIN));
  assertThat(jwt.extractUsername(token)).isEqualTo("antonis");}
 @Test void shortSecretIsRejected(){
  assertThatThrownBy(()->new JwtService("short",60)).isInstanceOf(IllegalArgumentException.class);}
}
