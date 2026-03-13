package com.telusko.springai.controller;

import com.telusko.springai.model.ApiResponse;
import com.telusko.springai.model.Movie;
import com.telusko.springai.service.ChatService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/{message}")
    public ResponseEntity<ApiResponse<String>> chat(@PathVariable @NotBlank String message) {
        return ResponseEntity.ok(ApiResponse.ok(chatService.chat(message)));
    }

    @PostMapping("/memory")
    public ResponseEntity<ApiResponse<String>> chatWithMemory(@RequestParam @NotBlank String message) {
        return ResponseEntity.ok(ApiResponse.ok(chatService.chatWithMemory(message)));
    }

    @PostMapping("/recommend")
    public ResponseEntity<ApiResponse<String>> recommend(
            @RequestParam @NotBlank String type,
            @RequestParam @NotBlank String year,
            @RequestParam @NotBlank String lang) {
        return ResponseEntity.ok(ApiResponse.ok(chatService.recommendMovie(type, year, lang)));
    }

    @GetMapping("/movies")
    public ResponseEntity<ApiResponse<List<String>>> getMovies(@RequestParam @NotBlank String name) {
        return ResponseEntity.ok(ApiResponse.ok(chatService.getTopMovies(name)));
    }

    @GetMapping("/movie")
    public ResponseEntity<ApiResponse<Movie>> getMovie(@RequestParam @NotBlank String name) {
        return ResponseEntity.ok(ApiResponse.ok(chatService.getBestMovie(name)));
    }
}
