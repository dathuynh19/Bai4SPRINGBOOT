package com.example.huynhducdatb4.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@Slf4j
public class FileUploadService {

    @Value("${file.upload.dir}")
    private String uploadDir;

    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            log.warn("Empty file received for upload");
            return null;
        }

        try {
            // Validate file type
            String originalFileName = file.getOriginalFilename();
            if (!isValidImageFile(originalFileName)) {
                log.warn("Invalid file type: {}", originalFileName);
                return null;
            }

            // Create upload directory if it doesn't exist
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
                log.info("Created upload directory: {}", uploadDir);
            }

            // Generate unique filename
            String fileExtension = getFileExtension(originalFileName);
            String uniqueFileName = UUID.randomUUID() + "." + fileExtension;
            
            // Save file
            Path filePath = Paths.get(uploadDir, uniqueFileName);
            file.transferTo(filePath.toFile());
            
            log.info("File uploaded successfully: {}", uniqueFileName);
            
            // Return the file path that will be stored in database
            return "/uploads/" + uniqueFileName;
        } catch (IOException e) {
            log.error("Error uploading file", e);
            return null;
        }
    }

    public boolean deleteFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }

        try {
            // Remove the /uploads/ prefix if present
            String fileName = filePath.replace("/uploads/", "");
            Path path = Paths.get(uploadDir, fileName);
            
            if (Files.exists(path)) {
                Files.delete(path);
                log.info("File deleted successfully: {}", fileName);
                return true;
            }
            return false;
        } catch (IOException e) {
            log.error("Error deleting file: {}", filePath, e);
            return false;
        }
    }

    private boolean isValidImageFile(String fileName) {
        if (fileName == null) {
            return false;
        }
        
        String lowerCase = fileName.toLowerCase();
        return lowerCase.endsWith(".jpg") || 
               lowerCase.endsWith(".jpeg") || 
               lowerCase.endsWith(".png") || 
               lowerCase.endsWith(".gif") || 
               lowerCase.endsWith(".webp");
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "jpg";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }
}
