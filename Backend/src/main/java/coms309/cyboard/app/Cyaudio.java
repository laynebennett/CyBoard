package coms309.cyboard.app;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class Cyaudio {

    public byte[] getAudioFile(String filename) throws IOException {
        if (filename.contains("..") || filename.contains("/")) {
            throw new IOException("Invalid filename: " + filename);
        }

        try {
            ClassPathResource resource = new ClassPathResource("audio/" + filename);
            return Files.readAllBytes(resource.getFile().toPath());
        } catch (IOException e) {
            Path filePath = Paths.get("src/main/resources/audio/" + filename);
            if (!Files.exists(filePath)) {
                throw new IOException("Audio file not found: " + filename);
            }
            return Files.readAllBytes(filePath);
        }
    }
}
