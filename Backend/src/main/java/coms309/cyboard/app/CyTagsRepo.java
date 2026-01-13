package coms309.cyboard.app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CyTagsRepo extends JpaRepository<CyTags, Long> {
    Optional<CyTags> findByName(String name);
    boolean existsByName(String name);
    List<CyTags> findByNameContainingIgnoreCase(String q);
}
