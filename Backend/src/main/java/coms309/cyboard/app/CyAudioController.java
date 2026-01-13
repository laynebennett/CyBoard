package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;

@RestController
@RequestMapping("/api/audio")
public class CyAudioController {

    @Autowired
    private Cyaudio cyaudio;

    @GetMapping("/{filename}")
    public ResponseEntity<byte[]> getAudio(@PathVariable String filename) {
        try {
            if (filename.contains("..")) {
                return ResponseEntity.badRequest().build();
            }

            byte[] audioData = cyaudio.getAudioFile(filename);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("audio/mpeg"))
                    .body(audioData);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
