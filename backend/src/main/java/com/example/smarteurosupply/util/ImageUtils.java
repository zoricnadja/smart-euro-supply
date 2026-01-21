package com.example.smarteurosupply.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;

@Slf4j
public class ImageUtils {

    public static void saveImage(MultipartFile file, String dir, String filename) throws IOException {
        if (file.isEmpty()) throw new IllegalArgumentException("File is empty");
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        if (extension == null) {
            throw new IllegalArgumentException("File has no extension");
        }
        Path directory = Paths.get(dir);
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory, filename + ".*")) {
            for (Path existingFile : stream) {
                Files.deleteIfExists(existingFile);
            }
        }
        Path targetPath = directory.resolve(filename + "." + extension);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
    }

    public static String getImageFilename(String dir, String filename) throws IOException {
        if (dir == null || filename == null || dir.isBlank() || filename.isBlank()) {
            return null;
        }

        Path directory = Paths.get(dir).toAbsolutePath().normalize();

        try (DirectoryStream<Path> stream =
                     Files.newDirectoryStream(directory, filename + ".*")) {
            for (Path path : stream) {
                return path.getFileName().toString();
            }
        }

        return null;
    }

}
