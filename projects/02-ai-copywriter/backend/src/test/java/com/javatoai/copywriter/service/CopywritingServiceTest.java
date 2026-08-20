/*
 * CopywritingServiceTest.java
 *
 * Created on 2026-08-20
 *
 * Copyright (C) 2026 Volkswagen AG, All rights reserved.
 */

package com.javatoai.copywriter.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.javatoai.copywriter.config.AiProperties;
import com.javatoai.copywriter.dto.CopywritingDtos.GenerateRequest;
import com.javatoai.copywriter.dto.CopywritingDtos.Platform;
import com.javatoai.copywriter.dto.CopywritingDtos.Tone;
import com.javatoai.copywriter.exception.CopywritingGenerationException;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import dev.langchain4j.model.chat.ChatModel;

class CopywritingServiceTest {

  private final ChatModel chatModel = mock(ChatModel.class);
  private final CopywritingPromptFactory promptFactory = new CopywritingPromptFactory();
  private final GenerateRequest request = new GenerateRequest(
          "周末露营",
          Platform.REDNOTE,
          Tone.RELAXED,
          "第一次露营的年轻人",
          "突出轻装出发"
  );

  @Test
  void generatesThreeCandidatesFromJson() {
    when(chatModel.chat(contains("周末露营"))).thenReturn(validJson());
    CopywritingService service = serviceWithKey("test-key");

    var response = service.generate(request);

    assertThat(response.platform()).isEqualTo("小红书");
    assertThat(response.tone()).isEqualTo("轻松");
    assertThat(response.candidates()).hasSize(3);
    assertThat(response.candidates().get(0).hashtags()).containsExactly("露营", "周末");
  }

  @Test
  void acceptsJsonWrappedInMarkdownFence() {
    when(chatModel.chat(contains("周末露营")))
            .thenReturn("```json\n" + validJson() + "\n```");
    CopywritingService service = serviceWithKey("test-key");

    assertThat(service.generate(request).candidates()).hasSize(3);
  }

  @Test
  void rejectsWrongCandidateCount() {
    when(chatModel.chat(contains("周末露营"))).thenReturn("""
                                                                  {"candidates":[{"title":"一条","content":"正文","hashtags":[]}]}
                                                                  """);
    CopywritingService service = serviceWithKey("test-key");

    assertThatThrownBy(() -> service.generate(request))
            .isInstanceOf(CopywritingGenerationException.class)
            .hasMessageContaining("3 条");
  }

  @Test
  void rejectsMissingApiKeyBeforeCallingModel() {
    CopywritingService service = serviceWithKey("");

    assertThatThrownBy(() -> service.generate(request))
            .isInstanceOf(CopywritingGenerationException.class)
            .hasMessageContaining("AI_API_KEY");
  }

  private CopywritingService serviceWithKey(String apiKey) {
    return new CopywritingService(
            chatModel,
            new AiProperties("https://example.com/v1", apiKey, "test-model"),
            promptFactory,
            new ObjectMapper()
    );
  }

  private String validJson() {
    return """
            {
              "candidates": [
                {"title":"逃离城市","content":"带上帐篷去吹风。","hashtags":["露营","周末"]},
                {"title":"轻装露营","content":"第一次露营也不用搬家。","hashtags":["新手露营"]},
                {"title":"周末出发","content":"把两天时间留给山野。","hashtags":[]}
              ]
            }
            """;
  }
}
