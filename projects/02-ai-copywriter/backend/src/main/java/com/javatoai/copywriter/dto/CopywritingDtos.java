/*
 * CopywritingDtos.java
 *
 * Created on 2026-08-20
 *
 * Copyright (C) 2026 Volkswagen AG, All rights reserved.
 */

package com.javatoai.copywriter.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class CopywritingDtos {

  private CopywritingDtos() {
  }

  public enum Platform {
    MOMENTS("朋友圈"),
    REDNOTE("小红书"),
    WECHAT("公众号");

    private final String label;

    Platform(String label) {
      this.label = label;
    }

    public String label() {
      return label;
    }
  }

  public enum Tone {
    PROFESSIONAL("专业"),
    RELAXED("轻松"),
    PROMOTIONAL("种草"),
    STORY("故事");

    private final String label;

    Tone(String label) {
      this.label = label;
    }

    public String label() {
      return label;
    }
  }

  public record GenerateRequest(
          @NotBlank(message = "主题不能为空")
          @Size(max = 200,
                message = "主题不能超过 200 个字符")
          String topic,

          @NotNull(message = "请选择目标平台")
          Platform platform,

          @NotNull(message = "请选择文案风格")
          Tone tone,

          @Size(max = 100,
                message = "目标受众不能超过 100 个字符")
          String audience,

          @Size(max = 500,
                message = "补充要求不能超过 500 个字符")
          String requirements
  ) {
  }

  public record Candidate(
          String title,
          String content,
          List<String> hashtags
  ) {
  }

  public record GenerateResponse(
          String platform,
          String tone,
          List<Candidate> candidates
  ) {
  }

  public record ModelOutput(List<Candidate> candidates) {
  }
}
