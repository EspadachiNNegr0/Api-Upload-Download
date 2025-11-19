package com.duark.controller;

import com.duark.repository.ImageMetadata;
import com.duark.service.ImageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("images")
public class ImageController {

    private final ImageService imageService;

    public ImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadimage(
            @RequestParam("file") MultipartFile file
    ) {
        String ownerId = "123";

        try {
            ImageMetadata metadata = imageService.uploadImage(file, ownerId);

            return ResponseEntity
                    .ok(
                            Map.ofEntries(
                                    Map.entry("imageId", metadata.id().toHexString()),
                                    Map.entry("originalname", metadata.originalname()),
                                    Map.entry("size", metadata.size())
                            ));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/{imageId}")
    public ResponseEntity<Resource> downloadimage(
            @PathVariable String imageId
    ) {
        try {
            ImageMetadata metadata = imageService.getImageMetadata(imageId);
            Resource resource = imageService.getImageResource(imageId);

            return ResponseEntity
                    .ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + metadata.originalname() + "\""
                    )
                    .contentType(MediaType.parseMediaType(metadata.mimeType()))
                    .contentLength(metadata.size())
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
