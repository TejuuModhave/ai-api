package com.telusko.springai.service;

import com.telusko.springai.model.Movie;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ChatService {

    private final ChatClient simpleChatClient;
    private final ChatClient memoryChatClient;
    private final ChatMemory chatMemory = MessageWindowChatMemory.builder().build();

    public ChatService(OpenAiChatModel chatModel, ChatClient.Builder builder) {
        this.simpleChatClient = ChatClient.create(chatModel);
        this.memoryChatClient = builder
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    public String chat(String message) {
        ChatResponse response = simpleChatClient.prompt(message).call().chatResponse();
        log.debug("Model: {}", response.getMetadata().getModel());
        return response.getResult().getOutput().getText();
    }

    public String chatWithMemory(String message) {
        return memoryChatClient.prompt(message).call().content();
    }

    public String recommendMovie(String type, String year, String lang) {
        String template = """
                I want to watch a {type} movie tonight with a good rating,
                looking for movies around {year}.
                The language I'm looking for is {lang}.
                Suggest one specific movie and tell me the cast and length.

                Response format:
                1. Movie Name
                2. Basic plot
                3. Cast
                4. Length
                5. IMDB rating
                """;

        Prompt prompt = new PromptTemplate(template)
                .create(Map.of("type", type, "year", year, "lang", lang));

        return simpleChatClient.prompt(prompt).call().content();
    }

    public List<String> getTopMovies(String name) {
        return simpleChatClient.prompt()
                .user(u -> u.text("List top 5 movies of {name}").param("name", name))
                .call()
                .entity(new ListOutputConverter(new DefaultConversionService()));
    }

    public Movie getBestMovie(String name) {
        return simpleChatClient.prompt()
                .user(u -> u.text("Get me the best movie of {name} with full details").param("name", name))
                .call()
                .entity(new BeanOutputConverter<>(Movie.class));
    }
}
