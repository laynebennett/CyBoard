package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/tags")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class CyTagsController {

    @Autowired
    private CyTagsRepo tagRepo;

    @Autowired
    private CyPostRepo postRepo;

    @GetMapping
    public List<CyTags> getAllTags() {
        return tagRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CyTags> getTagById(@PathVariable Long id) {
        return tagRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<CyTags> getTagByName(@PathVariable String name) {
        return tagRepo.findByName(name).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<CyTags> createTag(@RequestBody CyTags tag) {
        if (tagRepo.existsByName(tag.getName())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(tagRepo.save(tag));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CyTags> updateTag(@PathVariable Long id, @RequestBody CyTags updatedTag) {
        Optional<CyTags> tag = tagRepo.findById(id);
        if (tag.isPresent()) {
            tag.get().setName(updatedTag.getName());
            return ResponseEntity.ok(tagRepo.save(tag.get()));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTag(@PathVariable Long id) {
        if (tagRepo.existsById(id)) {
            tagRepo.deleteById(id);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body("Tag deleted successfully");
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{tagId}/posts")
    public ResponseEntity<Set<CyPost>> getPostsByTag(@PathVariable Long tagId) {
        return tagRepo.findById(tagId).map(tag -> ResponseEntity.ok(tag.getPosts())).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<Set<CyTags>> getTagsForPost(@PathVariable Long postId) {
        return postRepo.findById(postId).map(post -> ResponseEntity.ok(post.getTags())).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/post/{postId}/tag/{tagId}")
    public ResponseEntity<String> addTagToPost(@PathVariable Long postId, @PathVariable Long tagId) {
        Optional<CyPost> post = postRepo.findById(postId);
        Optional<CyTags> tag = tagRepo.findById(tagId);
        if (post.isPresent() && tag.isPresent()) {
            post.get().addTag(tag.get());
            postRepo.save(post.get());
            return ResponseEntity.ok("Tag added to post successfully");
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/post/{postId}/tag/{tagId}")
    public ResponseEntity<String> removeTagFromPost(@PathVariable Long postId, @PathVariable Long tagId) {
        Optional<CyPost> post = postRepo.findById(postId);
        if (post.isPresent()) {
            post.get().removeTag(tagId);
            postRepo.save(post.get());
            return ResponseEntity.ok("Tag removed from post successfully");
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/post/{postId}/tags")
    public ResponseEntity<String> addMultipleTagsToPost(@PathVariable Long postId, @RequestBody List<Long> tagIds) {
        Optional<CyPost> post = postRepo.findById(postId);
        if (post.isPresent()) {
            for (Long tagId : tagIds) {
                tagRepo.findById(tagId).ifPresent(tag -> post.get().addTag(tag));
            }
            postRepo.save(post.get());
            return ResponseEntity.ok("Tags added to post successfully");
        }
        return ResponseEntity.notFound().build();
    }
}
