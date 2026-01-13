package coms309.cyboard.app;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/post")
public class CyPostController {

    @Autowired
    private CyPostRepo postRepo;

    @Autowired
    private CyUserRepo userRepo;


     // POST - Create a new post

    @PostMapping
    public ResponseEntity<?> createPost(@RequestBody CyPost postDetails) {
        try {
            if (postDetails == null) {
                return ResponseEntity.badRequest().body("{\"message\":\"Post cannot be null\"}");
            }

            if (postDetails.getImageURL() == null || postDetails.getImageURL().isEmpty()) {
                return ResponseEntity.badRequest().body("{\"message\":\"Image URL is required\"}");
            }

            if (postDetails.getUser() == null || postDetails.getUser().getId() == null) {
                return ResponseEntity.badRequest().body("{\"message\":\"User is required\"}");
            }

            CyUser user = userRepo.getCyUserById(postDetails.getUser().getId());
            if (user == null) {
                return ResponseEntity.badRequest().body("{\"message\":\"User not found\"}");
            }


            postDetails.setAuthor(user.getUsername());
            CyPost saved = postRepo.save(postDetails);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error creating post\"}");
        }
    }


     // GET - Get all posts

    @GetMapping
    public ResponseEntity<?> getAllPosts() {
        try {
            List<CyPost> posts = postRepo.findAll();
            return ResponseEntity.ok(posts);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error fetching posts\"}");
        }
    }


     // GET - Get post by ID

    @GetMapping("/{id}")
    public ResponseEntity<?> getPostById(@PathVariable Long id) {
        try {
            return postRepo.findById(id)
                    .map(post -> ResponseEntity.ok(post))
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error fetching post\"}");
        }
    }

    @GetMapping("/market/{id}")
    public ResponseEntity<CyMarket> getCyMarketById(@PathVariable Long id) {

        CyPost post = postRepo.findById(id).orElse(null);

        CyMarket market = post.getMarketInfo();

        if (market == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(market);
    }


     // GET - Get posts by author username

    @GetMapping("/username/{author}")
    public ResponseEntity<?> getPostsByAuthor(@PathVariable String author) {
        try {
            List<CyPost> posts = postRepo.findAll()
                    .stream()
                    .filter(p -> p.getAuthor() != null && p.getAuthor().equals(author))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(posts);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error fetching posts by author\"}");
        }
    }


     // PUT - Update post

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePost(@PathVariable Long id, @RequestBody CyPost postDetails) {
        try {
            if (!postRepo.existsById(id)) {
                return ResponseEntity.notFound().build();
            }

            Optional<CyPost> updatedOptional = postRepo.findById(id);

            if (updatedOptional.isPresent()) {
                CyPost updated = updatedOptional.get();

                if(!postDetails.getTitle().isEmpty()){
                    updated.setTitle(postDetails.getTitle());
                }

                if(!postDetails.getContent().isEmpty()){
                    updated.setContent(postDetails.getContent());
                }

                if(!postDetails.getImageURL().isEmpty()){
                    updated.setImageURL(postDetails.getImageURL());
                }

                if(!postDetails.getClassification().isEmpty()){
                    updated.setClassification(postDetails.getClassification());
                }

                if (!postDetails.getAuthor().isEmpty()){
                    updated.setAuthor(postDetails.getAuthor());
                }

                //no updating likes because it's being stupid

                if(!postDetails.getUser().getUsername().isEmpty()){
                    updated.setUser(userRepo.getCyUserById(postDetails.getUser().getId()));
                }

                if(!postDetails.getTags().isEmpty()){
                    updated.setTags(postDetails.getTags());
                }


                postRepo.save(updated);
                return ResponseEntity.ok(updated);
            }else{
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error updating post\"}");
        }
    }

     // PUT - Update likes

    @PutMapping("/{id}/like")
    public ResponseEntity<?> updateLikes(@PathVariable Long id) {
        try {
            return postRepo.findById(id)
                    .map(post -> {
                        post.setLikes(post.getLikes() + 1);
                        CyPost updated = postRepo.save(post);
                        return ResponseEntity.ok(updated);
                    })
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error updating likes\"}");
        }
    }


     // DELETE - Delete post by ID

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePost(@PathVariable Long id) {
        try {
            if (!postRepo.existsById(id)) {
                return ResponseEntity.notFound().build();
            }

            postRepo.deleteById(id);
            return ResponseEntity.ok("{\"message\":\"Post deleted successfully\"}");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error deleting post\"}");
        }
    }
}
