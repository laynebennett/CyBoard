package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/search")
public class SearchController {

    @Autowired
    private CyTagsRepo tagRepo;

    @Autowired
    private CyUserRepo userRepo;

    @Autowired
    private CyPostRepo postRepo;

    @Autowired
    private SearchHistoryRepo searchHistoryRepo;

    @Autowired
    private SearchResultRepo searchResultRepo;

    @GetMapping
    public SearchResult search(@RequestParam("q") String q) {

        List<CyTags> tags = tagRepo.findByNameContainingIgnoreCase(q);
        List<CyUser> users = userRepo.findByUsernameContainingIgnoreCase(q);

        SearchResult search = new SearchResult();
        search.setTags(new HashSet<>(tags));
        search.setUsers(new HashSet<>(users));

        // DON'T save the SearchResult
        // SearchResult savedSearch = searchResultRepo.save(search);


        return search; // Return the transient object
    }

    /*@GetMapping("/tag/{tag}")
    public List<CyPost> searchPostByTag(@RequestParam("tag") String tag) {

        return postRepo.findAllByTag(tag);
    }*/

}
