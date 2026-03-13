package com.telusko.springai.controller;

import com.telusko.springai.model.ApiResponse;
import com.telusko.springai.service.ImageService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Validated
@RestController
@RequestMapping("/api/image")
@RequiredArgsConstructor
public class ImageController {

    private final ImageService imageService;

    @GetMapping("/generate")
    public ResponseEntity<ApiResponse<String>> generate(@RequestParam @NotBlank String prompt) {
        return ResponseEntity.ok(ApiResponse.ok(imageService.generateImage(prompt)));
    }

    @PostMapping("/describe")
    public ResponseEntity<ApiResponse<String>> describe(
            @RequestParam @NotBlank String query,
            @RequestParam MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.ok(imageService.describeImage(query, file)));
    }
}
