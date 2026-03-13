package com.telusko.springai;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.ai.openai.api-key=test-key",
        "spring.ai.ollama.base-url=http://localhost:11434"
})
class SpringAiUnifiedApplicationTests {

    @Test
    void contextLoads() {
        // Verify the Spring application context starts without errors
    }
}
