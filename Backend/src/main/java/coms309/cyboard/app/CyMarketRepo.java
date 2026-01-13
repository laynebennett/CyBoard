package coms309.cyboard.app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CyMarketRepo extends JpaRepository<CyMarket, Long> {

    // Find market by post ID using the relationship
    @Query("SELECT m FROM CyMarket m WHERE m.cyPost.id = :postId")
    CyMarket findByPostId(@Param("postId") Long postId);
}