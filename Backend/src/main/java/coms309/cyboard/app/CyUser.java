package coms309.cyboard.app;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@Entity
@Table(name = "users")
public class CyUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private Boolean isPrivate;

    private int followers;

    private int following;

    // NEW FIELDS FOR GOOGLE OAUTH
    @Column(name = "google_id", unique = true)
    private String googleId;

    @Column(name = "auth_provider")
    private String authProvider;

    @OneToMany(mappedBy = "user")
    @JsonIgnore
    private List<CyPost> posts;

    public CyUser() {}

    public CyUser(String username, String email, String password, Boolean isPrivate) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.isPrivate = isPrivate;
        this.followers = 0;
        this.following = 0;
        this.authProvider = "LOCAL";
    }

    // EXISTING GETTERS AND SETTERS
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Boolean getIsPrivate() {
        return isPrivate;
    }

    public void setIsPrivate(Boolean isPrivate) {
        this.isPrivate = isPrivate;
    }

    public int getFollowers() {
        return followers;
    }

    public void setFollowers(int followers) {
        this.followers = followers;
    }

    public int getFollowing() {
        return following;
    }

    public void setFollowing(int following) {
        this.following = following;
    }

    public List<CyPost> getPosts() {
        return posts;
    }

    public void setPosts(List<CyPost> posts) {
        this.posts = posts;
    }

    // NEW GETTERS AND SETTERS FOR OAUTH
    public String getGoogleId() {
        return googleId;
    }

    public void setGoogleId(String googleId) {
        this.googleId = googleId;
    }

    public String getAuthProvider() {
        return authProvider;
    }

    public void setAuthProvider(String authProvider) {
        this.authProvider = authProvider;
    }

    @Override
    public String toString() {
        return this.username != null ? this.username : "User ID: " + this.id;
    }
}
