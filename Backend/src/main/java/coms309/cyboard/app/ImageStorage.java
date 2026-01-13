package coms309.cyboard.app;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Iterator;
import javax.imageio.*;
import javax.imageio.stream.*;
import java.nio.file.Files;

@RestController
@RequestMapping("/image")
public class ImageStorage {

    private String imagePath = "/tmp/images/";

    @PostMapping
    public String uploadImage(@RequestParam("image") MultipartFile file,
                              @RequestParam(value = "quality", defaultValue = "0.5") float quality) {
        try {
            File dir = new File(imagePath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String fileName = file.getOriginalFilename();
            String compressedName = "compressed_" + fileName;

            // Convert MultipartFile to temporary File
            File tempFile = File.createTempFile("upload_", fileName);
            file.transferTo(tempFile);

            // Compress the image
            File compressedFile = imageCompression(tempFile, fileName, quality);

            // Move compressed file to final location
            String filePath = imagePath + compressedName;
            Files.copy(compressedFile.toPath(), new File(filePath).toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            // Clean up temporary files
            tempFile.delete();
            compressedFile.delete();

            // Create URL (use relative path, not full filesystem path)
            String imageURL = "http://coms-3090-012.class.las.iastate.edu:8080/image/" + compressedName;

            //NEED TO ADD IMAGEURL TO MYSQL

            return imageURL;

        } catch (Exception ex) {
            ex.printStackTrace();
            return "Upload failed. " + ex.getMessage();
        }
    }

    @GetMapping(path = "/{imageName}", produces = MediaType.IMAGE_JPEG_VALUE)
    public byte[] getImageById(@PathVariable String imageName) throws IOException {
        File imageFile = new File(imagePath + imageName);
        if (!imageFile.exists()) {
            throw new IOException("Image not found: " + imageName);
        }
        return Files.readAllBytes(imageFile.toPath());
    }

    @DeleteMapping("/{imageName}")
    public String deleteImage(@PathVariable String imageName) {
        File file = new File(imagePath + imageName);
        if (file.delete()) {
            return "File deleted successfully";
        } else {
            return "Failed to delete the file";
        }
    }

    private File imageCompression(File input, String fileName, float quality) throws IOException {
        BufferedImage image = ImageIO.read(input);

        File compressedImageFile = File.createTempFile("compressed_", fileName);
        OutputStream os = new FileOutputStream(compressedImageFile);

        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        ImageWriter writer = writers.next();

        ImageOutputStream ios = ImageIO.createImageOutputStream(os);
        writer.setOutput(ios);

        ImageWriteParam param = writer.getDefaultWriteParam();

        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(quality);
        writer.write(null, new IIOImage(image, null, null), param);

        os.close();
        ios.close();
        writer.dispose();

        return compressedImageFile;
    }
}