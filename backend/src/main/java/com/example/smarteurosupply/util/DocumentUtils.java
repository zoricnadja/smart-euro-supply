package com.example.smarteurosupply.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public final class DocumentUtils {

    public static List<String> saveFiles(
            List<MultipartFile> files,
            Path directory
    ) throws IOException {

        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException("No files provided");
        }

        Files.createDirectories(directory);

        clearDirectory(directory);

        List<String> savedFiles = new ArrayList<>();

        for (MultipartFile file : files) {
            validateFile(file);

            String filename = file.getOriginalFilename();

            Path target = directory.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        }

        return savedFiles;
    }

    public static void clearDirectory(Path directory) throws IOException {
        if (!Files.exists(directory)) return;

        try (var paths = Files.list(directory)) {
            paths
                    .filter(Files::isRegularFile)
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            throw new RuntimeException("Failed to delete file: " + path, e);
                        }
                    });
        }
    }

    private static void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
    }
}
