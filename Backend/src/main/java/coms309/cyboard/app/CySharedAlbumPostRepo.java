package coms309.cyboard.app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CySharedAlbumPostRepo extends JpaRepository<CySharedAlbumPost, Long> {
    List<CySharedAlbumPost> findByAlbum_Id(Long albumId);
}
