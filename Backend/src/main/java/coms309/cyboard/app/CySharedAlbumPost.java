package coms309.cyboard.app;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "shared_album_posts")
public class CySharedAlbumPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "album_id")
    @JsonBackReference
    private CySharedAlbum album;

    @ManyToOne
    @JoinColumn(name = "post_id")
    private CyPost post;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public CySharedAlbum getAlbum() { return album; }
    public void setAlbum(CySharedAlbum album) { this.album = album; }

    public CyPost getPost() { return post; }
    public void setPost(CyPost post) { this.post = post; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
