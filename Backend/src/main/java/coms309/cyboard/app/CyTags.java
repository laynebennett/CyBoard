package coms309.cyboard.app;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "tags")
public class CyTags {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @JsonIgnore
    @ManyToMany(mappedBy = "tags", fetch = FetchType.LAZY)
    private Set<CyPost> posts = new HashSet<>();

    // ONE-TO-ONE RELATIONSHIP - NEW
    @OneToOne(mappedBy = "tag", cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = true)
    @JsonIgnore
    private CyTagMetadata metadata;

    public CyTags() {
    }

    public CyTags(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<CyPost> getPosts() {
        return posts;
    }

    public void setPosts(Set<CyPost> posts) {
        this.posts = posts;
    }


    public CyTagMetadata getMetadata() {
        return metadata;
    }

    public void setMetadata(CyTagMetadata metadata) {
        this.metadata = metadata;
    }

    @Override
    public String toString() {
        return "CyTags{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}
