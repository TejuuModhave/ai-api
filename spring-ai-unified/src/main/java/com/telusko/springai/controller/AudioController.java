package com.telusko.springai.controller;

import com.telusko.springai.model.ApiResponse;
import com.telusko.springai.service.AudioService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Validated
@RestController
@RequestMapping("/api/audio")
@RequiredArgsConstructor
public class AudioController {

    private final AudioService audioService;

    @PostMapping("/tts")
    public ResponseEntity<byte[]> textToSpeech(@RequestParam @NotBlank String text) {
        byte[] audioBytes = audioService.textToSpeech(text);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"speech.mp3\"")
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(audioBytes);
    }

    @PostMapping("/stt")
    public ResponseEntity<ApiResponse<String>> speechToText(
            @RequestParam MultipartFile file,
            @RequestParam(defaultValue = "") String language) {
        return ResponseEntity.ok(ApiResponse.ok(audioService.speechToText(file, language)));
    }
}
