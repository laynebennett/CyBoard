package coms309.cyboard.app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CyPostRepo extends JpaRepository<CyPost, Long> {
   // List<CyPost> findByAuthor(String author);

   // List<CyPost> findByClassification(String classification);
}
