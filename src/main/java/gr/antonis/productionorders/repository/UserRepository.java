package gr.antonis.productionorders.repository;
import gr.antonis.productionorders.domain.AppUser;import org.springframework.data.jpa.repository.JpaRepository;import java.util.Optional;
public interface UserRepository extends JpaRepository<AppUser,Long>{
 Optional<AppUser> findByUsername(String u); boolean existsByUsername(String u); boolean existsByEmail(String e);}
