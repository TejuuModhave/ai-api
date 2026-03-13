package com.telusko.springai.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RequiredArgsConstructor
@Service
public class AudioService {

    private final OpenAiAudioTranscriptionModel transcriptionModel;
    private final OpenAiAudioSpeechModel speechModel;

    public byte[] textToSpeech(String text) {
        return speechModel.call(text);
    }

    public String speechToText(MultipartFile file, String language) {
        OpenAiAudioTranscriptionOptions.Builder optionsBuilder = OpenAiAudioTranscriptionOptions.builder()
                .responseFormat(OpenAiAudioApi.TranscriptResponseFormat.TEXT);

        if (language != null && !language.isBlank()) {
            optionsBuilder.language(language);
        }

        AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(file.getResource(), optionsBuilder.build());

        return transcriptionModel.call(prompt).getResult().getOutput();
    }
}
