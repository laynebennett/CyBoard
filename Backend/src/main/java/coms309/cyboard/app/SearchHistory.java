package coms309.cyboard.app;

import jakarta.persistence.*;
import org.springframework.core.annotation.MergedAnnotations;

import java.util.List;

@Entity
@Table(name = "history")
public class SearchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String query;

    private String username;


    public SearchHistory(String query, String username) {
        this.query = query;
        this.username = username;
    }

    public SearchHistory() {}

    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}

    public String getQuery() {return query;}
    public void setQuery(String query) {this.query = query;}

    public String getUsername() {return username;}
    public void setUsername(String username) {this.username = username;}

}
