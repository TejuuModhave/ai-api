package com.telusko.springai.controller;

import com.telusko.springai.model.ApiResponse;
import com.telusko.springai.rag.RagService;
import com.telusko.springai.service.EmbeddingService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/embedding")
@RequiredArgsConstructor
public class EmbeddingController {

    private final EmbeddingService embeddingService;
    private final RagService ragService;

    @PostMapping("/embed")
    public ResponseEntity<ApiResponse<float[]>> embed(@RequestParam @NotBlank String text) {
        return ResponseEntity.ok(ApiResponse.ok(embeddingService.embed(text)));
    }

    @PostMapping("/similarity")
    public ResponseEntity<ApiResponse<Double>> similarity(
            @RequestParam @NotBlank String text1,
            @RequestParam @NotBlank String text2) {
        return ResponseEntity.ok(ApiResponse.ok(embeddingService.cosineSimilarity(text1, text2)));
    }

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<List<Document>>> search(
            @RequestParam @NotBlank String query,
            @RequestParam(defaultValue = "3") @Min(1) int topK) {
        return ResponseEntity.ok(ApiResponse.ok(embeddingService.similaritySearch(query, topK)));
    }

    @PostMapping("/rag")
    public ResponseEntity<ApiResponse<String>> ragQuery(@RequestParam @NotBlank String query) {
        return ResponseEntity.ok(ApiResponse.ok(ragService.answerWithRag(query)));
    }
}
