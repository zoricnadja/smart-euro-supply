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

    public static Path saveImage(MultipartFile file, String dir, String filename) throws IOException {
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
        return targetPath;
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
                        } catch (IOException e) {
                            throw new RuntimeException("Failed to delete file: " + path, e);
                        }
                    });
        }
    }

    public static void deleteDirectory(Path directory) throws IOException {
        clearDirectory(directory);
        Files.deleteIfExists(directory);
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

    public static List<String> updateImages(Path directory, List<MultipartFile> newImages, List<String> imagesToDelete, String baseUrl) throws IOException {
        Files.createDirectories(directory);
        List<String> currentImages = getImages(directory, baseUrl);

        Deque<Runnable> rollbacks = new ArrayDeque<>();
        List<Path> backupsToDelete = new ArrayList<>();

        try {
            if (imagesToDelete != null) {
                for (String url : imagesToDelete) {
                    String filename = extractFilenameFromUrl(url);
                    Path file = directory.resolve(filename);
                    if (Files.exists(file)) {
                        Path backup = directory.resolve(filename + ".tmp");
                        Files.move(file, backup, StandardCopyOption.REPLACE_EXISTING);

                        backupsToDelete.add(backup);
                        rollbacks.push(() -> quietMove(backup, file));

                        currentImages.remove(url);
                    }
                }
            }

            if (newImages != null) {
                for (MultipartFile file : newImages) {
                    String filename = UUID.randomUUID() + "." + getExtension(file);
                    Path target = directory.resolve(filename);

                    Files.copy(file.getInputStream(), target);
                    rollbacks.push(() -> quietDelete(target));

                    currentImages.add(baseUrl + filename);
                }
            }

            for (Path backup : backupsToDelete) quietDelete(backup);
            return currentImages;

        } catch (Exception e) {
            log.error("Error detected, rolling back changes...");
            while (!rollbacks.isEmpty()) rollbacks.pop().run();
            throw new IOException("Transaction failed, rolled back.", e);
        }
    }

    private static void quietMove(Path source, Path target) {
        try { Files.move(source, target, StandardCopyOption.REPLACE_EXISTING); } catch (IOException ignored) {}
    }
    private static void quietDelete(Path target) {
        try { Files.deleteIfExists(target); } catch (IOException ignored) {}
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
