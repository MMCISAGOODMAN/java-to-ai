/*
 * CopywritingPromptFactory.java
 *
 * Created on 2026-08-20
 *
 * Copyright (C) 2026 Volkswagen AG, All rights reserved.
 */

package com.javatoai.copywriter.service;

import com.javatoai.copywriter.dto.CopywritingDtos.GenerateRequest;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class CopywritingPromptFactory {

  public String create(GenerateRequest request) {
    String audience = StringUtils.hasText(request.audience())
                      ? request.audience().trim()
                      : "普通互联网用户";
    String requirements = StringUtils.hasText(request.requirements())
                          ? request.requirements().trim()
                          : "无";

    return """
            你是一名资深中文内容策划。请根据下面信息生成 3 条彼此差异明显、可直接发布的候选文案。
            
            主题：%s
            发布平台：%s
            文案风格：%s
            目标受众：%s
            补充要求：%s
            
            平台规则：
            - 朋友圈：自然、简洁，正文控制在 80～180 字，可适量使用 emoji。
            - 小红书：标题有吸引力，正文分段清晰，结尾提供 3～6 个话题标签。
            - 公众号：标题专业但有吸引力，正文给出可扩展的导语或摘要，避免夸张承诺。
            
            输出要求：
            1. 只输出合法 JSON，不要 Markdown 代码块，不要解释。
            2. 必须严格遵守以下结构：
            {"candidates":[
              {"title":"标题","content":"正文","hashtags":["标签1","标签2"]},
              {"title":"标题","content":"正文","hashtags":["标签1","标签2"]},
              {"title":"标题","content":"正文","hashtags":["标签1","标签2"]}
            ]}
            3. candidates 必须恰好 3 条；hashtags 没有时返回空数组。
            4. 不编造数据，不使用“绝对、第一、百分百”等无法验证的表述。
            """.formatted(
            request.topic().trim(),
            request.platform().label(),
            request.tone().label(),
            audience,
            requirements
                         );
  }
}
