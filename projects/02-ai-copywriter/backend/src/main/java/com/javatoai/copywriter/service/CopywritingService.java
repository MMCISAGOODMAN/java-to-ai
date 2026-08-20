/*
 * CopywritingService.java
 *
 * Created on 2026-08-20
 *
 * Copyright (C) 2026 Volkswagen AG, All rights reserved.
 */

package com.javatoai.copywriter.service;

import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javatoai.copywriter.config.AiProperties;
import com.javatoai.copywriter.dto.CopywritingDtos.Candidate;
import com.javatoai.copywriter.dto.CopywritingDtos.GenerateRequest;
import com.javatoai.copywriter.dto.CopywritingDtos.GenerateResponse;
import com.javatoai.copywriter.dto.CopywritingDtos.ModelOutput;
import com.javatoai.copywriter.exception.CopywritingGenerationException;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import dev.langchain4j.model.chat.ChatModel;

@Service
public class CopywritingService {

  private final ChatModel chatModel;
  private final AiProperties aiProperties;
  private final CopywritingPromptFactory promptFactory;
  private final ObjectMapper objectMapper;

  public CopywritingService(ChatModel chatModel,
                            AiProperties aiProperties,
                            CopywritingPromptFactory promptFactory,
                            ObjectMapper objectMapper) {
    this.chatModel = chatModel;
    this.aiProperties = aiProperties;
    this.promptFactory = promptFactory;
    this.objectMapper = objectMapper;
  }

  public GenerateResponse generate(GenerateRequest request) {
    if (!StringUtils.hasText(aiProperties.apiKey())) {
      throw new CopywritingGenerationException(
              "AI_API_KEY 未配置，请设置环境变量后重启服务"
      );
    }

    String raw;
    try {
      raw = chatModel.chat(promptFactory.create(request));
    } catch (RuntimeException error) {
      throw new CopywritingGenerationException("模型调用失败：" + safeMessage(error), error);
    }

    ModelOutput output = parseModelOutput(raw);
    List<Candidate> candidates = output.candidates();
    if (candidates == null || candidates.size() != 3) {
      throw new CopywritingGenerationException("模型未返回 3 条候选文案，请重新生成");
    }

    for (Candidate candidate : candidates) {
      if (candidate == null
          || !StringUtils.hasText(candidate.title())
          || !StringUtils.hasText(candidate.content())) {
        throw new CopywritingGenerationException("模型返回的候选文案不完整，请重新生成");
      }
    }

    List<Candidate> normalized = candidates.stream()
                                           .map(candidate -> new Candidate(
                                                   candidate.title().trim(),
                                                   candidate.content().trim(),
                                                   candidate.hashtags() == null ? List.of() : candidate.hashtags()
                                           ))
                                           .toList();

    return new GenerateResponse(
            request.platform().label(),
            request.tone().label(),
            normalized
    );
  }

  private ModelOutput parseModelOutput(String raw) {
    if (!StringUtils.hasText(raw)) {
      throw new CopywritingGenerationException("模型返回了空内容，请重新生成");
    }

    String json = stripMarkdownFence(raw.trim());
    try {
      return objectMapper.readValue(json, ModelOutput.class);
    } catch (JsonProcessingException error) {
      throw new CopywritingGenerationException("模型返回格式异常，请重新生成", error);
    }
  }

  private String stripMarkdownFence(String text) {
    if (!text.startsWith("```")) {
      return text;
    }

    int firstLineBreak = text.indexOf('\n');
    int closingFence = text.lastIndexOf("```");
    if (firstLineBreak < 0 || closingFence <= firstLineBreak) {
      return text;
    }
    return text.substring(firstLineBreak + 1, closingFence).trim();
  }

  private String safeMessage(Throwable error) {
    return StringUtils.hasText(error.getMessage()) ? error.getMessage() : "未知错误";
  }
}
