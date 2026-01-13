package coms309.cyboard.app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/*
 * Note: I used AI assistance to learn about password hashing with BCrypt
 * and implementing secure authentication in Spring Boot.
 */

@Repository
public interface CyUserRepo extends JpaRepository<CyUser, Long> {

    Optional<CyUser> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    CyUser getCyUserById(Long id);

    CyUser getCyUserByUsername(String username);

    List<CyUser> findByUsernameContainingIgnoreCase(String q);

    Optional<CyUser> findByEmail(String email);

    Optional<CyUser> findByGoogleId(String googleId);
}
