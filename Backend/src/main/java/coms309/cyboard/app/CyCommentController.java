package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/comments")
public class CyCommentController {

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";

    @Autowired
    private CyCommentRepo commentRepo;

    // POST - Create comment
    @PostMapping
    public String createComment(@RequestBody CyComment comment) {
        if (comment == null || comment.getContent() == null || comment.getAuthor() == null || comment.getPostId() == null) {
            return failure;
        }

        commentRepo.save(comment);
        return success;
    }

    // GET all comments
    @GetMapping
    public List<CyComment> getAllComments() {
        return commentRepo.findAll();
    }

    // GET comment by ID
    @GetMapping("/{id}")
    public CyComment getCommentById(@PathVariable long id) {
        return commentRepo.findById(id).orElse(null);
    }

    // Get comments by postID
    @GetMapping("/post/{postId}")
    public List<CyComment> getCommentsByPostId(@PathVariable long postId) {
        return commentRepo.findByPostId(postId);
    }

    // PUT - Update comment by ID
    @PutMapping("/{id}")
    public ResponseEntity<CyComment> updateComment(@PathVariable Long id, @RequestBody CyComment commentDetails) {
        // Find the existing comment
        Optional<CyComment> optionalComment = commentRepo.findById(id);

        if (optionalComment.isPresent()) {
            CyComment existingComment = optionalComment.get();

            // Update only the fields that were provided
            if (commentDetails.getContent() != null) {
                existingComment.setContent(commentDetails.getContent());
            }
            if (commentDetails.getAuthor() != null) {
                existingComment.setAuthor(commentDetails.getAuthor());
            }
            if (commentDetails.getPostId() != null) {
                existingComment.setPostId(commentDetails.getPostId());
            }

            CyComment updated = commentRepo.save(existingComment);
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE comment by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id) {
        if (commentRepo.existsById(id)) {
            commentRepo.deleteById(id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}