/*
 * AiCopywriterApplication.java
 *
 * Created on 2026-08-20
 *
 * Copyright (C) 2026 Volkswagen AG, All rights reserved.
 */

package com.javatoai.copywriter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class AiCopywriterApplication {

  public static void main(String[] args) {
    SpringApplication.run(AiCopywriterApplication.class, args);
  }
}
