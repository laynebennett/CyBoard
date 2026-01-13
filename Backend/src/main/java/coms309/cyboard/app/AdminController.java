package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/admins")
public class AdminController {

    @Autowired
    private AdminRepo adminRepo;

    @Autowired
    private CyUserRepo cyUserRepo;

    @PostMapping
    public ResponseEntity<?> addAdmin(@RequestBody Admin admin) {

        if(!cyUserRepo.existsByUsername(admin.getUsername())) {
            return ResponseEntity.badRequest().body("{\"message\":\"Couldn't find the user\"}");
        } else if(adminRepo.existsByUsername(admin.getUsername())){
            return  ResponseEntity.badRequest().body("{\"message\":\"User is already admin\"}");
        }else {
            Admin saved = adminRepo.save(admin);
            return ResponseEntity.ok(saved);
        }

    }



    @GetMapping
    public ResponseEntity<List<Admin>> getAllAdmins() {
        return ResponseEntity.ok(adminRepo.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Admin> getAdminById(@PathVariable long id) {

        Admin admin = adminRepo.findById(id).orElse(null);

        return ResponseEntity.ok(admin);
    }

    @GetMapping("/isAdmin/{username}")
    public boolean isAdmin(@PathVariable String username) {
        return adminRepo.existsByUsername(username);
    }

    @PutMapping
    public ResponseEntity<Admin> updateAdmin(@RequestBody Admin admin) {
        Admin saved = adminRepo.save(admin);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping
    public ResponseEntity<Admin> deleteAdmin(@RequestBody Admin admin) {
        adminRepo.delete(admin);
        return ResponseEntity.ok(admin);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Admin> deleteAdminById(@PathVariable long id) {
        Admin admin = adminRepo.findById(id).orElse(null);
        adminRepo.delete(admin);
        return ResponseEntity.ok(admin);
    }

}
