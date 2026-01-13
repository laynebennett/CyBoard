package coms309.cyboard.app;

import jakarta.persistence.*;

@Entity
@Table(name = "likes")
public class CyLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;//USERNAME OF THE PERSON LIKING

    private Long postId;//ID OF THE POST BEING LIKED

    private Boolean shown;

    @ManyToOne
    @JoinColumn(name = "post")
    private CyPost post;

    public CyLike(){

    }

    public CyLike(Long id, String username, Long postId, Boolean shown) {
        this.id = id;
        this.username = username; //USERNAME OF THE PERSON LIKING
        this.postId = postId; //ID OF THE POST BEING LIKED
        this.shown = shown;

    }

    public Long getId() { return id;}
    public void setId(Long id) { this.id = id;}

    public String getUsername() { return username;}
    public void setUsername(String username) { this.username = username;}

    public Long getPostId() { return postId;}
    public void setPostId(Long postId) { this.postId = postId;}

    public Boolean getShown() { return shown;}
    public void setShown(Boolean shown) { this.shown = shown;}

    public CyPost getPost() { return post;}
    public void setPost(CyPost post) { this.post = post;}
}

