package com.stu.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Component
public class FileUtils {

    @Value("${app.upload.path}")
    private String uploadPath;

    public String saveFile(MultipartFile file, String subDir) throws IOException {
        Path dir = Paths.get(uploadPath, subDir);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }
        String originalName = file.getOriginalFilename();
        String ext = originalName != null && originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf("."))
                : ".jpg";
        String filename = UUID.randomUUID() + ext;
        Path target = dir.resolve(filename);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/" + subDir + "/" + filename;
    }

    public byte[] readFile(String subDir, String filename) throws IOException {
        Path path = Paths.get(uploadPath, subDir, filename);
        return Files.readAllBytes(path);
    }
}
