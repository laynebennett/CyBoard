package coms309.cyboard.app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CySavedPostRepo extends JpaRepository<CySavedPost, Long> {

    List<CySavedPost> findByUser_Id(Long userId);

    List<CySavedPost> findByPost_Id(Long postId);
}
