package coms309.cyboard.app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CyCommentRepo extends JpaRepository<CyComment, Long> {
    List<CyComment> findByPostId(Long postId);
}
