package com.telusko.springai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
public class ImageService {

    private final OpenAiImageModel imageModel;
    private final ChatClient visionChatClient;

    public ImageService(OpenAiImageModel imageModel, OpenAiChatModel chatModel) {
        this.imageModel = imageModel;
        this.visionChatClient = ChatClient.create(chatModel);
    }

    public String generateImage(String prompt) {
        ImagePrompt imagePrompt = new ImagePrompt(prompt,
                OpenAiImageOptions.builder()
                        .quality("hd")
                        .height(1024)
                        .width(1024)
                        .style("natural")
                        .build());

        ImageResponse response = imageModel.call(imagePrompt);
        return response.getResult().getOutput().getUrl();
    }

    public String describeImage(String query, MultipartFile file) {
        return visionChatClient.prompt()
                .user(u -> u.text(query).media(MimeTypeUtils.IMAGE_JPEG, file.getResource()))
                .call()
                .content();
    }
}
