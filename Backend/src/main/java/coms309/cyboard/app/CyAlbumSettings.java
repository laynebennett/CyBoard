package coms309.cyboard.app;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "album_settings")
public class CyAlbumSettings {

    @Id
    private Long id;

    @OneToOne(cascade = CascadeType.ALL)
    @MapsId
    private CySharedAlbum album;

    private Boolean isPublic = false;
    private Boolean allowComments = true;
    private Boolean allowSharing = true;
    private LocalDateTime createdAt;
    private Long viewCount = 0L;
    private String coverImageURL;

    public CyAlbumSettings() {}

    public CyAlbumSettings(CySharedAlbum album) {
        this.album = album;
        this.createdAt = LocalDateTime.now();
    }

    // GETTERS & SETTERS
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public CySharedAlbum getAlbum() { return album; }
    public void setAlbum(CySharedAlbum album) { this.album = album; }  // ADD THIS!

    public Boolean getIsPublic() { return isPublic; }
    public void setIsPublic(Boolean isPublic) { this.isPublic = isPublic; }

    public Boolean getAllowComments() { return allowComments; }
    public void setAllowComments(Boolean allowComments) { this.allowComments = allowComments; }

    public Boolean getAllowSharing() { return allowSharing; }
    public void setAllowSharing(Boolean allowSharing) { this.allowSharing = allowSharing; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Long getViewCount() { return viewCount; }
    public void setViewCount(Long viewCount) { this.viewCount = viewCount; }

    public String getCoverImageURL() { return coverImageURL; }
    public void setCoverImageURL(String coverImageURL) { this.coverImageURL = coverImageURL; }

    @Override
    public String toString() {
        return "CyAlbumSettings{" +
                "id=" + id +
                ", isPublic=" + isPublic +
                ", allowComments=" + allowComments +
                ", allowSharing=" + allowSharing +
                ", viewCount=" + viewCount +
                '}';
    }
}
