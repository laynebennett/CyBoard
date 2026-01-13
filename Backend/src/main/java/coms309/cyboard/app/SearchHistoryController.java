package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;


import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/searchhistory")
public class SearchHistoryController {

    @Autowired
    private SearchHistoryRepo searchHistoryRepo;

    @PostMapping
    public SearchHistory addSearchHistory(@RequestBody SearchHistory searchHistory) {
        searchHistoryRepo.save(searchHistory);
        return searchHistory;
    }

    @GetMapping
    public List<SearchHistory> getAllSearchHistory() {
        List<SearchHistory> searchHistory = searchHistoryRepo.findAll();

        return searchHistory;
    }

    @GetMapping("/username/{username}")
    public List<SearchHistory> getAllSearchHistory(@PathVariable String username) {
        List<SearchHistory> searchHistory = searchHistoryRepo.findByUsername(username);

        return searchHistory;
    }

    @DeleteMapping("/username/{username}")
    @Transactional
    public ResponseEntity<?> deleteSearchHistory(@PathVariable String username) {
        searchHistoryRepo.deleteByUsername(username);
        return ResponseEntity.ok("Search history deleted");
    }

}