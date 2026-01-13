package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
public class CyUserController {

    @Autowired
    private CyUserRepo userRepo;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private static final String SUCCESS = "{\"message\":\"success\"}";
    private static final String FAILURE = "{\"message\":\"failure\"}";
    private static final String INVALID_EMAIL = "{\"message\":\"Email must be an @iastate.edu address\"}";
    private static final String DUPLICATE_USERNAME = "{\"message\":\"Username already exists\"}";
    private static final String DUPLICATE_EMAIL = "{\"message\":\"Email already exists\"}";
    private static final String INVALID_CREDENTIALS = "{\"message\":\"Invalid username or password\"}";

    @PostMapping("/signup")
    public String signup(@RequestBody CyUser user) {
        // Validate input
        if (user == null || user.getEmail() == null || user.getUsername() == null || user.getPassword() == null) {
            return FAILURE;
        }

        // Validate email format
        if (!isValidIaStateEmail(user.getEmail())) {
            return INVALID_EMAIL;
        }

        // Check duplicates
        if (userRepo.existsByUsername(user.getUsername())) {
            return DUPLICATE_USERNAME;
        }

        if (userRepo.existsByEmail(user.getEmail())) {
            return DUPLICATE_EMAIL;
        }

        // Hash password and save
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setAuthProvider("LOCAL");  // SET AUTH PROVIDER FOR LOCAL SIGNUP
        userRepo.save(user);
        return SUCCESS;
    }

    // POST - Login (Authenticate user)
    @PostMapping("/login")
    public String login(@RequestBody CyUser loginInfo) {
        String username = loginInfo.getUsername();
        String password = loginInfo.getPassword();

        if (username == null || password == null) {
            return FAILURE;
        }

        Optional<CyUser> optionalUser = userRepo.findByUsername(username);
        if (!optionalUser.isPresent()) {
            return INVALID_CREDENTIALS;
        }

        CyUser user = optionalUser.get();

        // CHECK IF USER HAS A PASSWORD (OAuth users don't)
        if (user.getPassword() == null) {
            return "{\"message\":\"This account uses Google Sign-In\"}";
        }

        if (passwordEncoder.matches(password, user.getPassword())) {
            return SUCCESS;
        }

        return INVALID_CREDENTIALS;
    }

    // GET - Get all users (passwords removed)
    @GetMapping
    public ResponseEntity<?> getAllUsers() {
        try {
            List<CyUser> users = userRepo.findAll();
            for (CyUser user : users) {
                user.setPassword(null);
            }
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error fetching users\"}");
        }
    }

    // GET user by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        try {
            Optional<CyUser> user = userRepo.findById(id);
            if (user.isPresent()) {
                user.get().setPassword(null);
                return ResponseEntity.ok(user.get());
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error fetching user\"}");
        }
    }

    // GET user by username
    @GetMapping("/username/{username}")
    public ResponseEntity<?> getUserByUsername(@PathVariable String username) {
        try {
            Optional<CyUser> user = userRepo.findByUsername(username);
            if (user.isPresent()) {
                user.get().setPassword(null);
                return ResponseEntity.ok(user.get());
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error fetching user\"}");
        }
    }

    // PUT - Update user by ID
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody CyUser userDetails) {
        try {
            Optional<CyUser> optionalUser = userRepo.findById(id);
            if (!optionalUser.isPresent()) {
                return ResponseEntity.notFound().build();
            }

            CyUser existingUser = optionalUser.get();

            // Update fields if provided
            if (userDetails.getUsername() != null && !userDetails.getUsername().isEmpty()) {
                existingUser.setUsername(userDetails.getUsername());
            }

            if (userDetails.getEmail() != null && !userDetails.getEmail().isEmpty()) {
                // ONLY VALIDATE EMAIL FOR LOCAL USERS
                if ("LOCAL".equals(existingUser.getAuthProvider())) {
                    if (!isValidIaStateEmail(userDetails.getEmail())) {
                        return ResponseEntity.badRequest()
                                .body("{\"message\":\"Invalid email format\"}");
                    }
                }
                existingUser.setEmail(userDetails.getEmail());
            }

            if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
                existingUser.setPassword(passwordEncoder.encode(userDetails.getPassword()));
            }

            if (userDetails.getIsPrivate() != null) {
                existingUser.setIsPrivate(userDetails.getIsPrivate());
            }

            CyUser updated = userRepo.save(existingUser);
            updated.setPassword(null);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error updating user\"}");
        }
    }

    // PUT - Update user by username
    @PutMapping("/username/{username}")
    public ResponseEntity<?> updateUserByUsername(@PathVariable String username, @RequestBody CyUser userDetails) {
        try {
            Optional<CyUser> optionalUser = userRepo.findByUsername(username);
            if (!optionalUser.isPresent()) {
                return ResponseEntity.notFound().build();
            }

            CyUser existingUser = optionalUser.get();

            // Update fields if provided
            if (userDetails.getUsername() != null && !userDetails.getUsername().isEmpty()) {
                existingUser.setUsername(userDetails.getUsername());
            }

            if (userDetails.getEmail() != null && !userDetails.getEmail().isEmpty()) {
                // ONLY VALIDATE EMAIL FOR LOCAL USERS
                if ("LOCAL".equals(existingUser.getAuthProvider())) {
                    if (!isValidIaStateEmail(userDetails.getEmail())) {
                        return ResponseEntity.badRequest()
                                .body("{\"message\":\"Invalid email format\"}");
                    }
                }
                existingUser.setEmail(userDetails.getEmail());
            }

            if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
                existingUser.setPassword(passwordEncoder.encode(userDetails.getPassword()));
            }

            if (userDetails.getIsPrivate() != null) {
                existingUser.setIsPrivate(userDetails.getIsPrivate());
            }

            CyUser updated = userRepo.save(existingUser);
            updated.setPassword(null);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error updating user\"}");
        }
    }

    // DELETE user by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            if (userRepo.existsById(id)) {
                userRepo.deleteById(id);
                return ResponseEntity.ok("{\"message\":\"User deleted successfully\"}");
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"message\":\"Error deleting user\"}");
        }
    }

    // Helper method - Force @iastate.edu email
    private boolean isValidIaStateEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        return email.toLowerCase().endsWith("@iastate.edu");
    }
}
