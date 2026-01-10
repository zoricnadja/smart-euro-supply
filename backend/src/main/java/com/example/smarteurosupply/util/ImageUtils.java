package com.example.smarteurosupply.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Slf4j
public class ImageUtils {

    public static void saveImage(MultipartFile file, String dir, String filename) throws IOException {
        if (file.isEmpty()) throw new IllegalArgumentException("File is empty");

        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        filename = filename + "." + extension;
        Path path = Paths.get(dir, filename);
        log.error("Path is {}", path);
        Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
    }
}
