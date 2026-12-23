package gr.antonis.productionorders.config;
import gr.antonis.productionorders.domain.*;import gr.antonis.productionorders.repository.*;
import org.springframework.boot.CommandLineRunner;import org.springframework.context.annotation.*;import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
@Configuration @Profile("dev")
public class SeedDataConfig{
 @Bean CommandLineRunner seed(UserRepository users,ProductRepository products,PasswordEncoder enc){
  return args->{
   if(users.count()==0) users.save(new AppUser("admin","admin@example.com",enc.encode("admin123"),gr.antonis.productionorders.domain.Role.ADMIN));
   if(products.count()==0){
    products.save(new Product("DOOR-STD-90","Standard Door 90cm","Interior door panel",new BigDecimal("145.00"),40));
    products.save(new Product("FRAME-OAK","Oak Frame","Solid oak frame",new BigDecimal("62.50"),25));
    products.save(new Product("HINGE-SS","Stainless Hinge","Pair of stainless hinges",new BigDecimal("8.90"),300));}};}}
