package gr.antonis.productionorders.domain;
import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="app_users")
public class AppUser{
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=50) private String username;
 @Column(nullable=false,unique=true,length=150) private String email;
 @Column(nullable=false,length=100) private String passwordHash;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Role role;
 @Column(nullable=false) private boolean enabled=true;
 @Column(nullable=false,updatable=false) private Instant createdAt;
 protected AppUser(){}
 public AppUser(String u,String e,String p,Role r){username=u;email=e;passwordHash=p;role=r;}
 @PrePersist void onCreate(){createdAt=Instant.now();}
 public Long getId(){return id;} public String getUsername(){return username;}
 public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;}
 public Role getRole(){return role;} public boolean isEnabled(){return enabled;}
 public Instant getCreatedAt(){return createdAt;}
}
