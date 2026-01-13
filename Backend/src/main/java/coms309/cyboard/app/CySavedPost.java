package coms309.cyboard.app;

import jakarta.persistence.*;

@Entity
@Table(name = "saved_posts")
public class CySavedPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private CyUser user;

    @ManyToOne
    @JoinColumn(name = "post_id")
    private CyPost post;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public CyUser getUser() { return user; }
    public void setUser(CyUser user) { this.user = user; }

    public CyPost getPost() { return post; }
    public void setPost(CyPost post) { this.post = post; }
}
