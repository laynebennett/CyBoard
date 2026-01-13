package coms309.cyboard.app;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "shared_albums")
public class CySharedAlbum {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private CyUser owner;

    @ManyToMany
    @JoinTable(
            name = "shared_album_users",
            joinColumns = @JoinColumn(name = "album_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    @JsonIgnore
    private Set<CyUser> users = new HashSet<>();

    @OneToMany(mappedBy = "album", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private Set<CySharedAlbumPost> posts = new HashSet<>();


    @OneToOne(mappedBy = "album", cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = true)
    @JsonIgnore
    private CyAlbumSettings settings;


    public CySharedAlbum() {
    }

    public CySharedAlbum(String name, CyUser owner) {
        this.name = name;
        this.owner = owner;
        this.users = new HashSet<>();
        this.posts = new HashSet<>();
    }

    // JSON PROPERTIES
    @JsonProperty("ownerId")
    public Long getOwnerId() {
        return owner != null ? owner.getId() : null;
    }

    @JsonProperty("ownerUsername")
    public String getOwnerUsername() {
        return owner != null ? owner.getUsername() : null;
    }

    // GETTERS & SETTERS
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

    public CyUser getOwner() {
        return owner;
    }

    public void setOwner(CyUser owner) {
        this.owner = owner;
    }

    public Set<CyUser> getUsers() {
        return users;
    }

    public void setUsers(Set<CyUser> users) {
        this.users = users;
    }

    public Set<CySharedAlbumPost> getPosts() {
        return posts;
    }

    public void setPosts(Set<CySharedAlbumPost> posts) {
        this.posts = posts;
    }

    public CyAlbumSettings getSettings() {
        return settings;
    }

    public void setSettings(CyAlbumSettings settings) {
        this.settings = settings;
    }

    // HELPER METHODS
    public void addUser(CyUser user) {
        if (this.users == null) {
            this.users = new HashSet<>();
        }
        this.users.add(user);
    }

    public void removeUser(CyUser user) {
        if (this.users != null) {
            this.users.remove(user);
        }
    }

    public int getUserCount() {
        return this.users != null ? this.users.size() : 0;
    }

    public int getPostCount() {
        return this.posts != null ? this.posts.size() : 0;
    }

    @Override
    public String toString() {
        return "CySharedAlbum{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", owner=" + (owner != null ? owner.getUsername() : "null") +
                ", userCount=" + getUserCount() +
                ", postCount=" + getPostCount() +
                '}';
    }
}
