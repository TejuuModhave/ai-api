package com.telusko.springai.rag;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Component
public class DataInitializer {

    private final VectorStore vectorStore;

    @PostConstruct
    public void initData() {
        TextReader reader = new TextReader(new ClassPathResource("product_details.txt"));
        TokenTextSplitter splitter = new TokenTextSplitter(100, 30, 5, 500, false);
        List<Document> documents = splitter.split(reader.get());
        vectorStore.add(documents);
        log.info("Vector store loaded with {} chunks.", documents.size());
    }
}
