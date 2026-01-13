package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/saved")
public class CySavedPostController {

    @Autowired
    private CySavedPostRepo savedPostRepo;


     //POST - Save a post

    @PostMapping
    public ResponseEntity<?> savPost(@RequestBody CySavedPost savedPost) {
        try {
            if (savedPost == null || savedPost.getUser() == null || savedPost.getPost() == null) {
                return ResponseEntity.badRequest().body("{\"message\":\"User and Post are required\"}");
            }

            CySavedPost saved = savedPostRepo.save(savedPost);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error saving post\"}");
        }
    }


     // GET - Get all saved posts

    @GetMapping
    public ResponseEntity<?> getAllSaved() {
        try {
            List<CySavedPost> saved = savedPostRepo.findAll();
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error fetching saved posts\"}");
        }
    }


     // GET - Get saved post by ID

    @GetMapping("/{id}")
    public ResponseEntity<?> getSavedById(@PathVariable Long id) {
        try {
            return savedPostRepo.findById(id)
                    .map(post -> ResponseEntity.ok(post))
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error fetching saved post\"}");
        }
    }


     // GET - Get saved posts by user ID

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getSavedByUser(@PathVariable Long userId) {
        try {
            List<CySavedPost> saved = savedPostRepo.findByUser_Id(userId);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error fetching saved posts by user\"}");
        }
    }


     // DELETE - Delete saved post by ID

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSaved(@PathVariable Long id) {
        try {
            if (savedPostRepo.existsById(id)) {
                savedPostRepo.deleteById(id);
                return ResponseEntity.ok("{\"message\":\"Saved post deleted successfully\"}");
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error deleting saved post\"}");
        }
    }
}
