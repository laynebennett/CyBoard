package coms309.cyboard.app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CySharedAlbumRepo extends JpaRepository<CySharedAlbum, Long> {
    List<CySharedAlbum> findByOwner_Id(Long ownerId);
}
