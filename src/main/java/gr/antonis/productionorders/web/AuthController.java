package gr.antonis.productionorders.web;
import gr.antonis.productionorders.service.AuthService;import gr.antonis.productionorders.web.Dtos.*;
import jakarta.validation.Valid;import org.springframework.http.*;import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth")
public class AuthController{
 private final AuthService service;public AuthController(AuthService s){service=s;}
 @PostMapping("/register") ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.register(r));}
 @PostMapping("/login") AuthResponse login(@Valid @RequestBody LoginRequest r){return service.login(r);}
 @GetMapping("/me") UserResponse me(Authentication a){return service.me(a.getName());}
}
