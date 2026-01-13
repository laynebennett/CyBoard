package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/shared-albums")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class CySharedAlbumController {

    @Autowired
    private CySharedAlbumRepo albumRepo;

    @Autowired
    private CySharedAlbumPostRepo albumPostRepo;

    @Autowired
    private CyUserRepo userRepo;

    @Autowired
    private CyPostRepo postRepo;

    // POST - Create album by ID
    @PostMapping
    public ResponseEntity<?> createAlbum(@RequestBody CySharedAlbum album) {
        try {
            if (album.getOwner() == null || album.getOwner().getId() == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Owner ID required"));
            }

            CyUser owner = userRepo.findById(album.getOwner().getId()).orElse(null);
            if (owner == null) {
                return ResponseEntity.status(404).body(Map.of("message", "User not found"));
            }

            album.setOwner(owner);
            CySharedAlbum savedAlbum = albumRepo.save(album);
            return ResponseEntity.ok(savedAlbum);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error creating album: " + e.getMessage()));
        }
    }

    // POST - Create album by username
    @PostMapping("/username/{username}")
    public ResponseEntity<?> createAlbumByUsername(@PathVariable String username, @RequestBody CySharedAlbum album) {
        try {
            CyUser owner = userRepo.getCyUserByUsername(username);
            if (owner == null) {
                return ResponseEntity.status(404).body(Map.of("message", "User not found"));
            }

            album.setOwner(owner);
            CySharedAlbum savedAlbum = albumRepo.save(album);
            return ResponseEntity.ok(savedAlbum);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error creating album: " + e.getMessage()));
        }
    }

    // GET - Get all albums
    @GetMapping
    public ResponseEntity<?> getAllAlbums() {
        try {
            List<CySharedAlbum> albums = albumRepo.findAll();
            return ResponseEntity.ok(albums);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error fetching albums"));
        }
    }

    // GET - Get album by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getAlbumById(@PathVariable Long id) {
        try {
            return albumRepo.findById(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error fetching album"));
        }
    }

    // GET - Get albums by owner ID
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<?> getAlbumsByOwner(@PathVariable Long ownerId) {
        try {
            if (!userRepo.existsById(ownerId)) {
                return ResponseEntity.status(404).body(Map.of("message", "User not found"));
            }

            List<CySharedAlbum> albums = albumRepo.findByOwner_Id(ownerId);
            return ResponseEntity.ok(albums);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error fetching albums"));
        }
    }

    // GET - Get albums by username
    @GetMapping("/user/{username}")
    public ResponseEntity<?> getAlbumsByUsername(@PathVariable String username) {
        try {
            CyUser user = userRepo.getCyUserByUsername(username);
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("message", "User not found"));
            }

            List<CySharedAlbum> albums = albumRepo.findByOwner_Id(user.getId());
            return ResponseEntity.ok(albums);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error fetching albums"));
        }
    }

    // PUT - Update album
    @PutMapping("/{id}")
    public ResponseEntity<?> updateAlbum(@PathVariable Long id, @RequestBody CySharedAlbum albumDetails) {
        try {
            return albumRepo.findById(id)
                    .map(album -> {
                        if (albumDetails.getName() != null && !albumDetails.getName().isEmpty()) {
                            album.setName(albumDetails.getName());
                        }
                        CySharedAlbum updated = albumRepo.save(album);
                        return ResponseEntity.ok(updated);
                    })
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error updating album"));
        }
    }

    // DELETE - Delete album
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAlbum(@PathVariable Long id) {
        try {
            if (!albumRepo.existsById(id)) {
                return ResponseEntity.notFound().build();
            }

            // Delete all album-post links
            List<CySharedAlbumPost> posts = albumPostRepo.findByAlbum_Id(id);
            albumPostRepo.deleteAll(posts);

            // Delete album
            albumRepo.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Album deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error deleting album"));
        }
    }

    // GET - Get posts in album
    @GetMapping("/{albumId}/posts")
    public ResponseEntity<?> getAlbumPosts(@PathVariable Long albumId) {
        try {
            if (!albumRepo.existsById(albumId)) {
                return ResponseEntity.notFound().build();
            }

            List<CySharedAlbumPost> albumPosts = albumPostRepo.findByAlbum_Id(albumId);
            List<CyPost> posts = albumPosts.stream()
                    .map(CySharedAlbumPost::getPost)
                    .filter(post -> post != null)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(posts);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error fetching posts"));
        }
    }

    // POST - Add post to album
    @PostMapping("/{albumId}/posts/{postId}")
    public ResponseEntity<?> addPostToAlbum(@PathVariable Long albumId, @PathVariable Long postId) {
        try {
            CySharedAlbum album = albumRepo.findById(albumId).orElse(null);
            if (album == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Album not found"));
            }

            CyPost post = postRepo.findById(postId).orElse(null);
            if (post == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Post not found"));
            }

            CySharedAlbumPost albumPost = new CySharedAlbumPost();
            albumPost.setAlbum(album);
            albumPost.setPost(post);
            albumPostRepo.save(albumPost);

            return ResponseEntity.ok(Map.of("message", "Post added to album"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error adding post to album"));
        }
    }

    // DELETE - Remove post from album
    @DeleteMapping("/{albumId}/posts/{postId}")
    public ResponseEntity<?> removePostFromAlbum(@PathVariable Long albumId, @PathVariable Long postId) {
        try {
            List<CySharedAlbumPost> posts = albumPostRepo.findByAlbum_Id(albumId);
            for (CySharedAlbumPost albumPost : posts) {
                if (albumPost.getPost() != null && albumPost.getPost().getId().equals(postId)) {
                    albumPostRepo.delete(albumPost);
                    return ResponseEntity.ok(Map.of("message", "Post removed from album"));
                }
            }
            return ResponseEntity.status(404).body(Map.of("message", "Post not found in album"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error removing post from album"));
        }
    }

    // GET - Get album settings
    @GetMapping("/{albumId}/settings")
    public ResponseEntity<?> getAlbumSettings(@PathVariable Long albumId) {
        try {
            if (!albumRepo.existsById(albumId)) {
                return ResponseEntity.notFound().build();
            }
            CySharedAlbum album = albumRepo.findById(albumId).orElse(null);
            if (album != null && album.getSettings() != null) {
                return ResponseEntity.ok(album.getSettings());
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error fetching settings"));
        }
    }

    // PUT - Update album settings
    @PutMapping("/{albumId}/settings")
    public ResponseEntity<?> updateAlbumSettings(@PathVariable Long albumId, @RequestBody CyAlbumSettings settings) {
        try {
            if (!albumRepo.existsById(albumId)) {
                return ResponseEntity.notFound().build();
            }
            CySharedAlbum album = albumRepo.findById(albumId).orElse(null);
            if (album != null) {
                settings.setAlbum(album);
                album.setSettings(settings);
                albumRepo.save(album);
                return ResponseEntity.ok(settings);
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error updating settings"));
        }
    }
}
