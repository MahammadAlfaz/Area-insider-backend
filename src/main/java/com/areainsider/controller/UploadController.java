package com.areainsider.controller;

import com.areainsider.dto.response.ApiResponse;
import com.areainsider.service.GcpStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/uploads")
@Tag(name = "File Upload", description = "File upload APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class UploadController {

    private final GcpStorageService gcpStorageService;

    @Autowired
    public UploadController(GcpStorageService gcpStorageService) {
        this.gcpStorageService = gcpStorageService;
    }

    @PostMapping(path = "/image",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload single image", description = "Upload a single image to S3")
    public ResponseEntity<ApiResponse<String>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "images") String folder) {

        String imageUrl = gcpStorageService.uploadFile(file, folder);
        System.out.println(System.getenv("GOOGLE_APPLICATION_CREDENTIALS"));

        return ResponseEntity.ok(
                ApiResponse.success(imageUrl, "Image uploaded successfully")
        );
    }

    /**
     * Upload multiple images
     * Frontend expects response format: { "urls": [...], "message": "..." }
     */
    @PostMapping(path = "/images",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload multiple images", description = "Upload multiple images to S3")
    public ResponseEntity<Map<String, Object>> uploadImages(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(defaultValue = "images") String folder) {

        List<String> imageUrls = gcpStorageService.uploadFiles(files, folder);

        // Return format compatible with frontend: { urls: [...], message: "..." }
        Map<String, Object> response = new HashMap<>();
        response.put("urls", imageUrls);
        response.put("message", "Images uploaded successfully");

        return ResponseEntity.ok(response);
    }

    @PostMapping(path = "/profile-image",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload profile image", description = "Upload profile image")
    public ResponseEntity<ApiResponse<String>> uploadProfileImage(
            @RequestParam("file") MultipartFile file) {

        String imageUrl = gcpStorageService.uploadFile(file, "profiles");

        return ResponseEntity.ok(
                ApiResponse.success(imageUrl, "Profile image uploaded successfully")
        );
    }

    /**
     * Upload review images
     * Frontend expects response format: { "urls": [...], "message": "..." }
     */
    @PostMapping(path = "/review-images",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload review images", description = "Upload images for a review")
    public ResponseEntity<Map<String, Object>> uploadReviewImages(
            @RequestParam("files") List<MultipartFile> files) {

        List<String> imageUrls = gcpStorageService.uploadFiles(files, "reviews");

        Map<String, Object> response = new HashMap<>();
        response.put("urls", imageUrls);
        response.put("message", "Review images uploaded successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Upload complaint images
     * Frontend expects response format: { "urls": [...], "message": "..." }
     */
    @PostMapping(path = "/complaint-images",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload complaint images", description = "Upload images for a complaint")
    public ResponseEntity<Map<String, Object>> uploadComplaintImages(
            @RequestParam("files") List<MultipartFile> files) {

        List<String> imageUrls = gcpStorageService.uploadFiles(files, "complaints");

        Map<String, Object> response = new HashMap<>();
        response.put("urls", imageUrls);
        response.put("message", "Complaint images uploaded successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Upload listing images
     * Frontend expects response format: { "urls": [...], "message": "..." }
     */
    @PostMapping(path = "/listing-images",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload listing images", description = "Upload images for a listing")
    public ResponseEntity<Map<String, Object>> uploadListingImages(
            @RequestParam("files") List<MultipartFile> files) {

        List<String> imageUrls = gcpStorageService.uploadFiles(files, "listings");

        Map<String, Object> response = new HashMap<>();
        response.put("urls", imageUrls);
        response.put("message", "Listing images uploaded successfully");

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/image")
    @Operation(summary = "Delete image", description = "Delete an image from S3")
    public ResponseEntity<ApiResponse<String>> deleteImage(
            @RequestParam String imageUrl) {

        gcpStorageService.deleteFile(imageUrl);

        return ResponseEntity.ok(
                ApiResponse.success("Image deleted successfully")
        );
    }

    @DeleteMapping("/images")
    @Operation(summary = "Delete multiple images", description = "Delete multiple images from S3")
    public ResponseEntity<ApiResponse<String>> deleteImages(
            @RequestParam List<String> imageUrls) {

        gcpStorageService.deleteFiles(imageUrls);

        return ResponseEntity.ok(
                ApiResponse.success("Images deleted successfully")
        );
    }
}