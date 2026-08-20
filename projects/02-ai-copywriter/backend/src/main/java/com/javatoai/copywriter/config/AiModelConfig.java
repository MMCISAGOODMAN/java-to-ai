/*
 * AiModelConfig.java
 *
 * Created on 2026-08-20
 *
 * Copyright (C) 2026 Volkswagen AG, All rights reserved.
 */

package com.javatoai.copywriter.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

@Configuration
public class AiModelConfig {

  @Bean
  public ChatModel chatModel(AiProperties properties) {
    return OpenAiChatModel.builder()
                          .baseUrl(properties.baseUrl())
                          .apiKey(StringUtils.hasText(properties.apiKey())
                                  ? properties.apiKey()
                                  : "not-configured")
                          .modelName(properties.model())
                          .timeout(Duration.ofMinutes(3))
                          .temperature(0.8)
                          .build();
  }
}
