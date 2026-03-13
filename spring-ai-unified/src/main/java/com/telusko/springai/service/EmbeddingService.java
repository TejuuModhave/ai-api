package com.telusko.springai.service;

import com.telusko.springai.util.VectorMathUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;
    private final VectorStore vectorStore;
    private final VectorMathUtil vectorMathUtil;

    public EmbeddingService(
            @Qualifier("openAiEmbeddingModel") EmbeddingModel embeddingModel,
            VectorStore vectorStore,
            VectorMathUtil vectorMathUtil) {
        this.embeddingModel = embeddingModel;
        this.vectorStore = vectorStore;
        this.vectorMathUtil = vectorMathUtil;
    }

    public float[] embed(String text) {
        return embeddingModel.embed(text);
    }

    public double cosineSimilarity(String text1, String text2) {
        return vectorMathUtil.cosineSimilarity(
                embeddingModel.embed(text1),
                embeddingModel.embed(text2));
    }

    public List<Document> similaritySearch(String query, int topK) {
        return vectorStore.similaritySearch(
                SearchRequest.builder().query(query).topK(topK).build());
    }
}
