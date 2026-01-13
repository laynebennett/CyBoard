package coms309.cyboard.app;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
public class CyComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String content; //
    private String author; //PERSON MAKING THE COMMENT
    private Long postId; //ID OF THE POST

    private LocalDateTime created_time;

    @PrePersist
    protected void onCreate() {
        this.created_time = LocalDateTime.now();
    }

    public CyComment() {

    }

    public CyComment(String content, String author, Long postId) {
        this.content = content;
        this.author = author;
        this.postId = postId;
    }

    public Long getID() { return id; }
    public void setID(Long id) { this.id = id; }

    public void setContent(String content) { this.content = content; }
    public String getContent() { return content; }

    public void setAuthor(String author) { this.author = author; }
    public String getAuthor() { return author; }

    public void setPostId(Long postId) { this.postId = postId; }
    public Long getPostId() { return postId; }

    public LocalDateTime getCreated_time() { return created_time;}
    public void setCreated_time(LocalDateTime created_time) { this.created_time = created_time;}
}
