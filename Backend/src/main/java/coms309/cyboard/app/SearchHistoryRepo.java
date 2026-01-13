package coms309.cyboard.app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SearchHistoryRepo extends JpaRepository<SearchHistory, Long> {

    List<SearchHistory> findByUsername(String username);

    void deleteByUsername(String username);
}
