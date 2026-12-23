package gr.antonis.productionorders.service;
import gr.antonis.productionorders.domain.*;import gr.antonis.productionorders.repository.UserRepository;
import gr.antonis.productionorders.security.JwtService;import gr.antonis.productionorders.web.Dtos.*;
import org.springframework.security.authentication.*;import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
@Service
public class AuthService{
 private final UserRepository users;private final PasswordEncoder encoder;
 private final AuthenticationManager authManager;private final JwtService jwt;
 public AuthService(UserRepository u,PasswordEncoder e,AuthenticationManager a,JwtService j){users=u;encoder=e;authManager=a;jwt=j;}
 /** The very first account bootstraps the system as ADMIN; later self-registrations are read-only VIEWERs. */
 @Transactional public AuthResponse register(RegisterRequest r){
  if(users.existsByUsername(r.username())) throw ApiExceptions.conflict("Username already exists");
  if(users.existsByEmail(r.email())) throw ApiExceptions.conflict("Email already exists");
  Role role=users.count()==0?Role.ADMIN:Role.VIEWER;
  AppUser saved=users.save(new AppUser(r.username(),r.email(),encoder.encode(r.password()),role));
  return new AuthResponse(jwt.generate(saved),saved.getUsername(),saved.getRole().name());}
 public AuthResponse login(LoginRequest r){
  authManager.authenticate(new UsernamePasswordAuthenticationToken(r.username(),r.password()));
  AppUser u=users.findByUsername(r.username()).orElseThrow(()->ApiExceptions.notFound("User"));
  return new AuthResponse(jwt.generate(u),u.getUsername(),u.getRole().name());}
 @Transactional(readOnly=true) public UserResponse me(String username){
  AppUser u=users.findByUsername(username).orElseThrow(()->ApiExceptions.notFound("User"));
  return new UserResponse(u.getId(),u.getUsername(),u.getEmail(),u.getRole().name());}
}
