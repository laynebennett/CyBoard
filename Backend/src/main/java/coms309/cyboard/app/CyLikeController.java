package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/like")

public class CyLikeController {

    private final String success = "{\"message\":\"success\"}";
    private final String failure = "{\"message\":\"failure\"}";
    private final String likedPostAlready = "{\"message\":\"liked post already, deleting like\"}";


    @Autowired
    private CyLikeRepo likeRepo;
    @Autowired
    private CyPostRepo postRepo;

    // POST
    @PostMapping
    public String addLike(@RequestBody CyLike cyLike) {
        if (cyLike == null)//failure if no input
            return failure;

        CyPost postLiked = postRepo.findById(cyLike.getPostId()).orElse(null);//find the post it is liking
        cyLike.setPost(postLiked);

        if (!likeRepo.findByPostIdAndUsername(cyLike.getPostId(), cyLike.getUsername()).isEmpty()){//if post already liked by user

            List<CyLike> alreadyLiked = likeRepo.findByPostIdAndUsername(cyLike.getPostId(), cyLike.getUsername());//list of likes on post already made by user (should be 1 max)
            likeRepo.deleteAll(alreadyLiked);//delete all if liking again
            if(postLiked != null) {//if post for postid
                postLiked.setLikes(likeRepo.findByPostId(cyLike.getPostId()).size());//update liked to number of likes on post
                postRepo.save(postLiked);//save changes to likes
                return likedPostAlready;
            } else {
                return failure;

            }

            }

        likeRepo.save(cyLike);//if not already liked, save the like
        if(postLiked != null) {//if post exists, update the likes on the post
            postLiked.setLikes(likeRepo.findByPostId(cyLike.getPostId()).size());
            postRepo.save(postLiked);
            return success;
        } else {
            return failure;

        }

    }

    //GET
    @GetMapping
    public List<CyLike> findAll() {
        return likeRepo.findAll();
    }

    @GetMapping("/{id}")
    public Optional<CyLike> findById(@PathVariable Long id) {
        return likeRepo.findById(id);
    }

    @GetMapping("/username/{username}")
    public List<CyLike> findByUsername(@PathVariable String username) {
        return likeRepo.findByUsername(username);
    }

    @GetMapping("/post/{postId}")
    public List<CyLike> findByPostId(@PathVariable Long postId) {
        return likeRepo.findByPostId(postId);
    }

    @GetMapping("/postshown/{postId}")
    public List<CyLike> findByPostIdAndShown(@PathVariable Long postId) {
        return likeRepo.findByPostIdAndShown(postId, true);
    }


    @GetMapping("/post/{postId}/{username}")
    public List<CyLike> findByPostAndUser(@PathVariable Long postId, @PathVariable String username) {
        return likeRepo.findByPostIdAndUsername(postId, username);
    }

    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<CyLike> updateLike(@RequestBody CyLike cyLike,  @PathVariable Long id) {
        if(likeRepo.existsById(id)) {
            cyLike.setId(id);
            CyLike updated = likeRepo.save(cyLike);
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.notFound().build();

        }
    }

    @PutMapping("/shown/{id}") //when called, toggles the boolean "shown" between true and false
    public ResponseEntity<CyLike> updateShown(@PathVariable Long id) {
        if(likeRepo.existsById(id)) {
            CyLike cyLike = likeRepo.findById(id).get();
            cyLike.setShown(!cyLike.getShown());
            CyLike updated = likeRepo.save(cyLike);
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteById(@PathVariable Long id) {
        if (likeRepo.existsById(id)) {
            likeRepo.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

}
