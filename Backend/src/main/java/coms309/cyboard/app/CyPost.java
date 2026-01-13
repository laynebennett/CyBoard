package coms309.cyboard.app;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "posts")
public class CyPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String content;
    private String imageURL;
    private String classification;
    private String author;
    private int likes;
    private LocalDateTime created_time;

    @PrePersist
    protected void onCreate() {
        this.created_time = LocalDateTime.now();
    }

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<CyReport> reports = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "user_id")
    private CyUser user;

    @ManyToMany
    @JoinTable(
            name = "post_tags",
            joinColumns = @JoinColumn(name = "post_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<CyTags> tags = new HashSet<>();

    // ONE-TO-ONE RELATIONSHIP
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "market_info_id")
    @JsonManagedReference
    CyMarket marketInfo;

    // CONSTRUCTORS
    public CyPost() {
    }

    public CyPost(String title, String content, String imageURL, String classification, CyUser cyUser, CyMarket marketInfo) {
        this.title = title;
        this.content = content;
        this.imageURL = imageURL;
        this.classification = classification;
        this.user = cyUser;
        this.tags = new HashSet<>();
        this.likes = 0;
        this.author = cyUser.getUsername();
        this.marketInfo = marketInfo;
    }

    // GETTERS & SETTERS
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImageURL() {
        return imageURL;
    }

    public void setImageURL(String imageURL) {
        this.imageURL = imageURL;
    }

    public String getClassification() {
        return classification;
    }

    public void setClassification(String classification) {
        this.classification = classification;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public CyUser getUser() {
        return user;
    }

    public void setUser(CyUser user) {
        this.user = user;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public Set<CyTags> getTags() {
        return tags;
    }

    public void setTags(Set<CyTags> tags) {
        this.tags = tags;
    }

    public CyMarket getMarketInfo() {
        return marketInfo;
    }

    public void setMarketInfo(CyMarket marketInfo) {
        this.marketInfo = marketInfo;
    }

    public LocalDateTime getCreatedTime() {
        return created_time;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.created_time = createdTime;
    }

    // TAG MANAGEMENT METHODS
    public void addTag(CyTags tag) {
        if (this.tags == null) {
            this.tags = new HashSet<>();
        }
        this.tags.add(tag);
        if (tag.getPosts() == null) {
            tag.setPosts(new HashSet<>());
        }
        tag.getPosts().add(this);
    }

    public void removeTag(Long tagId) {
        if (this.tags == null) {
            return;
        }
        CyTags tagToRemove = null;
        for (CyTags tag : this.tags) {
            if (tag.getId().equals(tagId)) {
                tagToRemove = tag;
                break;
            }
        }
        if (tagToRemove != null) {
            this.tags.remove(tagToRemove);
            if (tagToRemove.getPosts() != null) {
                tagToRemove.getPosts().remove(this);
            }
        }
    }

    public void removeTag(CyTags tag) {
        if (this.tags != null && this.tags.contains(tag)) {
            this.tags.remove(tag);
            if (tag.getPosts() != null) {
                tag.getPosts().remove(this);
            }
        }
    }

    public boolean hasTag(Long tagId) {
        if (this.tags == null) {
            return false;
        }
        for (CyTags tag : this.tags) {
            if (tag.getId().equals(tagId)) {
                return true;
            }
        }
        return false;
    }

    public int getTagCount() {
        return this.tags != null ? this.tags.size() : 0;
    }

    public void removeAllTags() {
        if (this.tags != null && !this.tags.isEmpty()) {
            Set<CyTags> tagsCopy = new HashSet<>(this.tags);
            for (CyTags tag : tagsCopy) {
                this.removeTag(tag);
            }
        }
    }

    public LocalDateTime getCreated_time() {
        return created_time;
    }

    public void addReport(CyReport report) {
        if (this.reports == null) {
            this.reports = new ArrayList<>();
        }
        this.reports.add(report);
        report.setPost(this);
    }

    public void removeReport(CyReport report) {
        if (this.reports != null) {
            this.reports.remove(report);
            report.setPost(null);
        }
    }

    public void setCreated_time(LocalDateTime created_time) {}

    @Override
    public String toString() {
        return "CyPost{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", likes=" + likes +
                ", tagCount=" + getTagCount() +
                '}';
    }
}
