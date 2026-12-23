package gr.antonis.productionorders.security;
import gr.antonis.productionorders.domain.AppUser;import io.jsonwebtoken.*;import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;import java.nio.charset.StandardCharsets;import java.util.Date;
@Service
public class JwtService{
 private final SecretKey key; private final long expirationMillis;
 public JwtService(@Value("${app.jwt.secret}") String secret,@Value("${app.jwt.expiration-minutes}") long minutes){
  if(secret.getBytes(StandardCharsets.UTF_8).length<32) throw new IllegalArgumentException("JWT secret must be at least 32 bytes");
  key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); expirationMillis=minutes*60_000;}
 public String generate(AppUser u){Date now=new Date();return Jwts.builder().subject(u.getUsername())
  .claim("role",u.getRole().name()).issuedAt(now).expiration(new Date(now.getTime()+expirationMillis)).signWith(key).compact();}
 public String extractUsername(String token){return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();}
}
