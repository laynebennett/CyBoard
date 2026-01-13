package coms309.cyboard.app;


import jakarta.persistence.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "search_result")
public class SearchResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToMany(cascade = {})
    @JoinTable(
            name = "search_result_tags",
            joinColumns = @JoinColumn(name = "search_result_id"),
            inverseJoinColumns = @JoinColumn(name = "tags_id")
    )
    private Set<CyTags> tags = new HashSet<>();

    @ManyToMany(cascade = {})
    @JoinTable(
            name = "search_result_users",
            joinColumns = @JoinColumn(name = "search_result_id"),
            inverseJoinColumns = @JoinColumn(name = "users_id")
    )
    private Set<CyUser> cyusers = new HashSet<>();


    public SearchResult(Set<CyTags> tags, Set<CyUser> cyusers) {
        this.tags = tags;
        this.cyusers = cyusers;
    }

    public SearchResult() {}

    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}

    public Set<CyTags> getTags() {return tags;}
    public void setTags(Set<CyTags> tags) {this.tags = tags;}

    public Set<CyUser> getUsers() {return cyusers;}
    public void setUsers(Set<CyUser> users) {this.cyusers = users;}

}
