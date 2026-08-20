/*
 * CopywritingController.java
 *
 * Created on 2026-08-20
 *
 * Copyright (C) 2026 Volkswagen AG, All rights reserved.
 */

package com.javatoai.copywriter.controller;

import java.util.Map;

import com.javatoai.copywriter.dto.CopywritingDtos.GenerateRequest;
import com.javatoai.copywriter.dto.CopywritingDtos.GenerateResponse;
import com.javatoai.copywriter.service.CopywritingService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class CopywritingController {

  private final CopywritingService copywritingService;

  public CopywritingController(CopywritingService copywritingService) {
    this.copywritingService = copywritingService;
  }

  @GetMapping("/health")
  public Map<String, String> health() {
    return Map.of("status", "ok");
  }

  @PostMapping("/copywriting/generate")
  public GenerateResponse generate(
          @Valid
          @RequestBody
          GenerateRequest request) {
    return copywritingService.generate(request);
  }
}
