package coms309.cyboard.app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CyLikeRepo extends JpaRepository<CyLike, Long> {
    List<CyLike> findByPostId(Long postId);
    List<CyLike> findByUsername(String username);
    List<CyLike> findByPostIdAndUsername(Long postId, String username);
    List<CyLike> findByPostIdAndShown(Long postId, Boolean shown);
}