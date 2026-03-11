package com.ratana.jobseekapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/images")
@Tag(name = "Image Upload", description = "Endpoints for uploading, retrieving and deleting images")
public class ImageUploadController {

    private static final String UPLOAD_DIR = "uploads/";
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final java.util.List<String> ALLOWED_TYPES = java.util.List.of(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    );

    @Operation(
            summary = "Upload a single image",
            description = "Accepts JPEG, PNG, GIF, WEBP. Max size: 5MB."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Image uploaded successfully"),
            @ApiResponse(responseCode = "400", description = "File is empty"),
            @ApiResponse(responseCode = "415", description = "Invalid file type"),
            @ApiResponse(responseCode = "413", description = "File exceeds 5MB limit")
    })

    @PostMapping(value = "/upload",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadImage(
            @Parameter(description = "Image file to upload", required = true,
                    content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                            schema = @Schema(type = "string", format = "binary")))
            @RequestParam("file") MultipartFile file) {

        Map<String, Object> response = new HashMap<>();

        // Validate file is not empty
        if (file.isEmpty()) {
            response.put("success", false);
            response.put("message", "File is empty. Please select an image.");
            return ResponseEntity.badRequest().body(response);
        }

        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            response.put("success", false);
            response.put("message", "Invalid file type. Allowed: JPEG, PNG, GIF, WEBP.");
            return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(response);
        }

        // Validate file size
        if (file.getSize() > MAX_FILE_SIZE) {
            response.put("success", false);
            response.put("message", "File exceeds the 5MB size limit.");
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(response);
        }

        try {
            // Ensure upload directory exists
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Generate a unique filename to avoid collisions
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : "";
            String uniqueFilename = UUID.randomUUID() + extension;

            // Save the file
            Path filePath = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            response.put("success", true);
            response.put("message", "Image uploaded successfully.");
            response.put("filename", uniqueFilename);
            response.put("originalName", originalFilename);
            response.put("size", file.getSize());
            response.put("url", "/api/images/" + uniqueFilename);

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            response.put("success", false);
            response.put("message", "Failed to upload image: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Upload multiple images
     * POST /api/images/upload-multiple
     */
    @Operation(
            summary = "Upload multiple images",
            description = "Upload up to many images at once. Each must be JPEG, PNG, GIF, or WEBP."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Returns result for each file")
    })
    @PostMapping("/upload-multiple")
    public ResponseEntity<Map<String, Object>> uploadMultipleImages(
            @RequestParam("files") MultipartFile[] files) {

        Map<String, Object> response = new HashMap<>();
        java.util.List<Map<String, Object>> uploadedFiles = new java.util.ArrayList<>();
        java.util.List<String> errors = new java.util.ArrayList<>();

        for (MultipartFile file : files) {
            Map<String, Object> fileResult = new HashMap<>();
            String originalFilename = file.getOriginalFilename();
            fileResult.put("originalName", originalFilename);

            if (file.isEmpty()) {
                fileResult.put("success", false);
                fileResult.put("message", "File is empty.");
                errors.add(originalFilename + ": empty file");
                uploadedFiles.add(fileResult);
                continue;
            }

            String contentType = file.getContentType();
            if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
                fileResult.put("success", false);
                fileResult.put("message", "Invalid file type.");
                errors.add(originalFilename + ": invalid type");
                uploadedFiles.add(fileResult);
                continue;
            }

            try {
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                String extension = originalFilename != null && originalFilename.contains(".")
                        ? originalFilename.substring(originalFilename.lastIndexOf("."))
                        : "";
                String uniqueFilename = UUID.randomUUID() + extension;
                Path filePath = uploadPath.resolve(uniqueFilename);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                fileResult.put("success", true);
                fileResult.put("filename", uniqueFilename);
                fileResult.put("size", file.getSize());
                fileResult.put("url", "/api/images/" + uniqueFilename);

            } catch (IOException e) {
                fileResult.put("success", false);
                fileResult.put("message", "Upload failed: " + e.getMessage());
                errors.add(originalFilename + ": " + e.getMessage());
            }

            uploadedFiles.add(fileResult);
        }

        response.put("files", uploadedFiles);
        response.put("totalUploaded", uploadedFiles.stream().filter(f -> Boolean.TRUE.equals(f.get("success"))).count());
        response.put("errors", errors);

        return ResponseEntity.ok(response);
    }

    /**
     * Serve/retrieve an uploaded image
     * GET /api/images/{filename}
     */
    @Operation(summary = "Get image by filename")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Returns the image file",
                    content = @Content(mediaType = "image/*")),
            @ApiResponse(responseCode = "404", description = "Image not found")
    })
    @GetMapping("/{filename}")
    public ResponseEntity<org.springframework.core.io.Resource> getImage(
            @PathVariable String filename) {
        try {
            Path filePath = Paths.get(UPLOAD_DIR).resolve(filename).normalize();
            org.springframework.core.io.Resource resource =
                    new org.springframework.core.io.UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            String contentType = Files.probeContentType(filePath);
            if (contentType == null) contentType = "application/octet-stream";

            return ResponseEntity.ok()
                    .header("Content-Type", contentType)
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Delete an uploaded image
     * DELETE /api/images/{filename}
     */
    @DeleteMapping("/{filename}")
    public ResponseEntity<Map<String, Object>> deleteImage(@PathVariable String filename) {
        Map<String, Object> response = new HashMap<>();
        try {
            Path filePath = Paths.get(UPLOAD_DIR).resolve(filename).normalize();
            boolean deleted = Files.deleteIfExists(filePath);

            if (deleted) {
                response.put("success", true);
                response.put("message", "Image deleted successfully.");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Image not found.");
                return ResponseEntity.notFound().build();
            }
        } catch (IOException e) {
            response.put("success", false);
            response.put("message", "Failed to delete image: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
