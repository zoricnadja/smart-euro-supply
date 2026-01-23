package com.example.smarteurosupply.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public final class ImageUtils {

    private ImageUtils() {}

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("jpg", "jpeg", "png", "webp", "gif");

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

    public static List<String> saveImages(
            List<MultipartFile> files,
            Path directory,
            String url
    ) throws IOException {

        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException("No image files provided");
        }

        Files.createDirectories(directory);

        clearDirectory(directory);

        List<String> savedFiles = new ArrayList<>();

        for (MultipartFile file : files) {
            validateFile(file);

            String extension = getExtension(file);
            String filename = UUID.randomUUID() + "." + extension;

            Path target = directory.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            savedFiles.add(url + filename);
        }

        return savedFiles;
    }

    public static List<String> getImages(Path directory, String url) throws IOException {
        if (!Files.exists(directory) || !Files.isDirectory(directory)) {
            return List.of();
        }

        try (var stream = Files.list(directory)) {
            return stream
                    .filter(Files::isRegularFile)
                    .map(path -> url + path.getFileName().toString())
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    public static void clearDirectory(Path directory) throws IOException {
        if (!Files.exists(directory)) return;

        try (var paths = Files.list(directory)) {
            paths
                    .filter(Files::isRegularFile)
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                            log.info("Deleted old image: {}", path);
                        } catch (IOException e) {
                            throw new RuntimeException("Failed to delete file: " + path, e);
                        }
                    });
        }
    }

    private static void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file is empty");
        }
    }

    private static String getExtension(MultipartFile file) {
        String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
        if (ext == null || !ALLOWED_EXTENSIONS.contains(ext.toLowerCase())) {
            throw new IllegalArgumentException("Unsupported image extension");
        }
        return ext.toLowerCase();
    }

    public static List<String> updateImages(
            Path directory,
            List<MultipartFile> newImages,
            List<String> imagesToDelete,
            String baseUrl
    ) throws IOException {

        Files.createDirectories(directory);

        List<String> currentImages = getImages(directory, baseUrl);
        log.info("Current images in directory: {}", currentImages.size());

        if (imagesToDelete != null && !imagesToDelete.isEmpty()) {
            for (String urlToDelete : imagesToDelete) {
                String filename = extractFilenameFromUrl(urlToDelete);
                if (filename != null && !filename.isBlank()) {
                    Path fileToDelete = directory.resolve(filename);
                    try {
                        if (Files.deleteIfExists(fileToDelete)) {
                            log.info("Deleted image: {}", filename);
                            currentImages.remove(urlToDelete);
                        } else {
                            log.warn("Image not found for deletion: {}", filename);
                        }
                    } catch (IOException e) {
                        log.error("Failed to delete image: {}", filename, e);
                        throw new IOException("Failed to delete image: " + filename, e);
                    }
                }
            }
        }
        log.info("New images in directory: {}", newImages);
        if (newImages != null && !newImages.isEmpty()) {
            log.info("Adding {} new images", newImages.size());

            for (MultipartFile file : newImages) {
                validateFile(file);

                String extension = getExtension(file);
                String filename = UUID.randomUUID() + "." + extension;

                Path target = directory.resolve(filename);
                Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

                String newImageUrl = baseUrl + filename;
                currentImages.add(newImageUrl);
                log.info("Added new image: {}", filename);
            }
        }

        log.info("Final image count: {}", currentImages.size());
        return currentImages;
    }

    public static String extractFilenameFromUrl(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }

        int lastSlashIndex = url.lastIndexOf('/');
        if (lastSlashIndex != -1 && lastSlashIndex < url.length() - 1) {
            return url.substring(lastSlashIndex + 1);
        }

        log.warn("Could not extract filename from URL: {}", url);
        return null;
    }
}
