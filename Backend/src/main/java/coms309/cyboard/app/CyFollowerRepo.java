package coms309.cyboard.app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CyFollowerRepo extends JpaRepository<CyFollower, Long> {

    CyFollower getCyFollowerById(Long id);

    List<CyFollower> findAllByFollower(String follower);

    List<CyFollower> findAllByFollowing(String following);

    List<CyFollower> findAllById(Long id);

    List<CyFollower> findAllByFollowerAndAccepted(String username, boolean accepted);

    List<CyFollower> findAllByFollowingAndAccepted(String username, boolean accepted);
}
