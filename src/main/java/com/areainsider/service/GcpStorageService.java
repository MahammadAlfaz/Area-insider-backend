package com.areainsider.service;

import com.areainsider.exception.BadRequestException;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.storage.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

@Service
public class GcpStorageService {

    private final Storage storage;

    // 🔴 CHANGE THIS to your actual bucket name
    private final String bucketName = "area-insider-storage-bucket";

    private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList(
            "image/jpeg",
            "image/png",
            "image/gif",
            "image/webp"
    );

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB

    public GcpStorageService() {
        try {
            this.storage = StorageOptions.newBuilder()
                    .setCredentials(
                            GoogleCredentials.fromStream(
                                    new FileInputStream("C:\\Users\\alfaz\\Downloads\\gentle-analyst-492815-q3-8299ccf704cf.json")
                            )
                    )
                    .build()
                    .getService();

        } catch (Exception e) {
            throw new RuntimeException("GCP init failed: " + e.getMessage());
        }
    }


    // ✅ Upload single file
    public String uploadFile(MultipartFile file, String folder) {
        validateFile(file);

        try {
            String fileName = generateFileName(file);
            String objectName = folder + "/" + fileName;

            BlobId blobId = BlobId.of(bucketName, objectName);

            BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                    .setContentType(file.getContentType())
                    .build();

            storage.create(blobInfo, file.getBytes());

            // Public URL
            return "https://storage.googleapis.com/" + bucketName + "/" + objectName;

        } catch (IOException e) {
            throw new BadRequestException("Failed to upload file: " + e.getMessage());
        }
    }

    // ✅ Upload multiple files
    public List<String> uploadFiles(List<MultipartFile> files, String folder) {
        List<String> urls = new ArrayList<>();

        for (MultipartFile file : files) {
            urls.add(uploadFile(file, folder));
        }

        return urls;
    }

    // ✅ Delete single file
    public void deleteFile(String fileUrl) {
        try {
            if (fileUrl == null || !fileUrl.contains(bucketName)) return;

            String objectName = fileUrl.substring(
                    fileUrl.indexOf(bucketName) + bucketName.length() + 1
            );

            storage.delete(bucketName, objectName);

        } catch (Exception e) {
            System.err.println("Failed to delete file: " + e.getMessage());
        }
    }

    // ✅ Delete multiple files
    public void deleteFiles(List<String> fileUrls) {
        for (String url : fileUrls) {
            deleteFile(url);
        }
    }

    // ✅ Validate file
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("File size exceeds maximum limit of 10MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BadRequestException(
                    "Invalid file type. Allowed types: JPEG, PNG, GIF, WebP");
        }
    }

    // ✅ Generate unique filename
    private String generateFileName(MultipartFile file) {
        String originalFileName = file.getOriginalFilename();
        String extension = "";

        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }

        return System.currentTimeMillis() + "_" + UUID.randomUUID() + extension;
    }
}