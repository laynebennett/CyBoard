package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/tags")
public class CyTagsAdminController {

    @Autowired
    private CyTagsRepo tagRepo;

    @Autowired
    private CyPostRepo postRepo;

    @Autowired
    private CyUserRepo userRepo;


    // Returns a bunch of tag stats for the dashboard
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getTagStatistics() {
        List<CyTags> allTags = tagRepo.findAll();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalTags", allTags.size());
        stats.put("totalPosts", postRepo.count());
        stats.put("topTags", getTopTags(allTags, 10));
        stats.put("unusedTags", countUnusedTags(allTags));

        return ResponseEntity.ok(stats);
    }

    // helper to get top tags
    private List<Map<String, Object>> getTopTags(List<CyTags> tags, int limit) {
        return tags.stream()
                .sorted((a, b) -> Integer.compare(b.getPosts().size(), a.getPosts().size()))
                .limit(limit)
                .map(this::tagToMap)
                .collect(Collectors.toList());
    }

    // helper to count unused tags
    private long countUnusedTags(List<CyTags> tags) {
        return tags.stream().filter(t -> t.getPosts().isEmpty()).count();
    }



    // Get all tags with post counts
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllTagsDetailed() {
        List<CyTags> tags = tagRepo.findAll();
        return ResponseEntity.ok(tags.stream().map(this::tagToMap).collect(Collectors.toList()));
    }

    // Get details for a specific tag
    @GetMapping("/{id}/details")
    public ResponseEntity<?> getTagDetails(@PathVariable Long id) {
        CyTags tag = tagRepo.findById(id).orElse(null);

        if (tag == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Tag not found");
        }

        Map<String, Object> details = tagToMap(tag);
        details.put("postIds", tag.getPosts().stream().map(CyPost::getId).collect(Collectors.toList()));

        return ResponseEntity.ok(details);
    }



    // create multiple tags at once
    @PostMapping("/bulk")
    public ResponseEntity<?> createMultipleTags(@RequestBody List<String> tagNames) {
        List<String> created = new ArrayList<>();
        List<String> skipped = new ArrayList<>();

        for (String tagName : tagNames) {
            if (tagRepo.existsByName(tagName)) {
                skipped.add(tagName);
            } else {
                tagRepo.save(new CyTags(tagName));
                created.add(tagName);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("created", created);
        result.put("skipped", skipped);
        result.put("createdCount", created.size());
        result.put("skippedCount", skipped.size());

        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    // delete multiple tags
    @DeleteMapping("/bulk")
    public ResponseEntity<?> deleteMultipleTags(@RequestBody List<Long> tagIds) {
        List<Long> deleted = new ArrayList<>();
        List<Long> notFound = new ArrayList<>();

        for (Long tagId : tagIds) {
            if (tagRepo.existsById(tagId)) {
                tagRepo.deleteById(tagId);
                deleted.add(tagId);
            } else {
                notFound.add(tagId);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("deleted", deleted);
        result.put("notFound", notFound);
        result.put("deletedCount", deleted.size());
        result.put("notFoundCount", notFound.size());

        return ResponseEntity.ok(result);
    }

    // get all unused tags
    @GetMapping("/unused")
    public ResponseEntity<List<Map<String, Object>>> getUnusedTags() {
        List<Map<String, Object>> unusedTags = tagRepo.findAll().stream()
                .filter(tag -> tag.getPosts().isEmpty())
                .map(tag -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", tag.getId());
                    m.put("name", tag.getName());
                    return m;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(unusedTags);
    }

    // delete all unused tags
    @DeleteMapping("/unused")
    public ResponseEntity<?> deleteUnusedTags() {
        List<CyTags> unusedTags = tagRepo.findAll().stream()
                .filter(tag -> tag.getPosts().isEmpty())
                .collect(Collectors.toList());

        tagRepo.deleteAll(unusedTags);

        Map<String, Object> result = new HashMap<>();
        result.put("deletedCount", unusedTags.size());
        result.put("message", "Deleted " + unusedTags.size() + " unused tags");

        return ResponseEntity.ok(result);
    }


    // merge two tags together
    @PostMapping("/merge")
    public ResponseEntity<?> mergeTags(@RequestBody Map<String, Long> mergeRequest) {
        Long sourceTagId = mergeRequest.get("sourceTagId");
        Long targetTagId = mergeRequest.get("targetTagId");

        if (sourceTagId == null || targetTagId == null) {
            return ResponseEntity.badRequest().body("Both sourceTagId and targetTagId are required");
        }

        if (sourceTagId.equals(targetTagId)) {
            return ResponseEntity.badRequest().body("Cannot merge a tag with itself");
        }

        CyTags sourceTag = tagRepo.findById(sourceTagId).orElse(null);
        CyTags targetTag = tagRepo.findById(targetTagId).orElse(null);

        if (sourceTag == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Source tag not found");
        }

        if (targetTag == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Target tag not found");
        }

        // move posts from source to target
        Set<CyPost> postsToMove = new HashSet<>(sourceTag.getPosts());
        for (CyPost post : postsToMove) {
            post.removeTag(sourceTagId);
            post.addTag(targetTag);
            postRepo.save(post);
        }

        tagRepo.delete(sourceTag);

        Map<String, Object> result = new HashMap<>();
        result.put("message", "Successfully merged tags");
        result.put("sourceTagName", sourceTag.getName());
        result.put("targetTagName", targetTag.getName());
        result.put("movedPosts", postsToMove.size());

        return ResponseEntity.ok(result);
    }



    // rename a tag
    @PutMapping("/{id}/rename")
    public ResponseEntity<?> renameTag(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String newName = request.get("newName");

        if (newName == null || newName.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("New name is required");
        }

        CyTags tag = tagRepo.findById(id).orElse(null);
        if (tag == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Tag not found");
        }

        if (tagRepo.existsByName(newName)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("A tag with this name already exists");
        }

        String oldName = tag.getName();
        tag.setName(newName);
        tagRepo.save(tag);

        Map<String, Object> result = new HashMap<>();
        result.put("message", "Tag renamed successfully");
        result.put("oldName", oldName);
        result.put("newName", newName);

        return ResponseEntity.ok(result);
    }

    // search tags by name
    @GetMapping("/search")
    public ResponseEntity<List<Map<String, Object>>> searchTags(@RequestParam String query) {
        List<Map<String, Object>> results = tagRepo.findAll().stream()
                .filter(tag -> tag.getName().toLowerCase().contains(query.toLowerCase()))
                .map(this::tagToMap)
                .collect(Collectors.toList());

        return ResponseEntity.ok(results);
    }

    // sort tags by post count
    @GetMapping("/sorted")
    public ResponseEntity<List<Map<String, Object>>> getTagsSorted(@RequestParam(defaultValue = "desc") String order) {
        List<Map<String, Object>> sorted = tagRepo.findAll().stream()
                .sorted((a, b) -> {
                    int cmp = Integer.compare(a.getPosts().size(), b.getPosts().size());
                    return order.equalsIgnoreCase("asc") ? cmp : -cmp;
                })
                .map(this::tagToMap)
                .collect(Collectors.toList());

        return ResponseEntity.ok(sorted);
    }


    // convert tag to map
    private Map<String, Object> tagToMap(CyTags tag) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", tag.getId());
        m.put("name", tag.getName());
        m.put("postCount", tag.getPosts().size());
        return m;
    }
}
