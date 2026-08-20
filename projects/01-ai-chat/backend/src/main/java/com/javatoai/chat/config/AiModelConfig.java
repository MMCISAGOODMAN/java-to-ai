package com.javatoai.chat.config;

import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import java.time.Duration;

@Configuration
public class AiModelConfig {

    @Bean
    public StreamingChatModel streamingChatModel(AiProperties properties) {
        return OpenAiStreamingChatModel.builder()
                .baseUrl(properties.baseUrl())
                .apiKey(StringUtils.hasText(properties.apiKey())
                        ? properties.apiKey()
                        : "not-configured")
                .modelName(properties.model())
                .timeout(Duration.ofMinutes(5))
                .accumulateToolCallId(false)
                .build();
    }
}
