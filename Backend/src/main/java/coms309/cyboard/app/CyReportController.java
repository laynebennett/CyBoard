package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/report")
public class CyReportController {

    @Autowired
    private CyReportRepo cyReportRepo;

    @Autowired
    private CyUserRepo cyUserRepo;

    @Autowired
    private CyPostRepo cyPostRepo;

    @PostMapping
    public ResponseEntity<?> save(@RequestBody CyReport cyReport) {

        if(!cyUserRepo.existsByUsername(cyReport.getReportedUser())){
            return ResponseEntity.badRequest().body("{\"message\":\"Couldn't find user to report\"}");
        }

        if(!cyUserRepo.existsByUsername(cyReport.getReportingUser())){
            return ResponseEntity.badRequest().body("{\"message\":\"Couldn't find the reporting user\"}");
        }

        CyPost post = cyPostRepo.findById(cyReport.getThePostId()).orElse(null);

        cyReport.setPost(post);
        post.addReport(cyReport);

        cyReportRepo.save(cyReport);
        cyPostRepo.save(post);
        return ResponseEntity.ok(cyReport);
    }

    @GetMapping
    public ResponseEntity<List<CyReport>> findAll() {
        return ResponseEntity.ok(cyReportRepo.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CyReport> findById(@PathVariable Long id) {
        Optional<CyReport> cyReport = cyReportRepo.findById(id);
        if (cyReport.isPresent()) {
            return ResponseEntity.ok(cyReport.get());
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody CyReport updatedReport) {
        Optional<CyReport> existingReport = cyReportRepo.findById(id);

        if (existingReport.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        updatedReport.setId(id);
        cyReportRepo.save(updatedReport);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        Optional<CyReport> cyReport = cyReportRepo.findById(id);

        if (cyReport.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        cyReportRepo.deleteById(id);
        return ResponseEntity.ok("{\"message\":\"Report deleted successfully\"}");
    }
}