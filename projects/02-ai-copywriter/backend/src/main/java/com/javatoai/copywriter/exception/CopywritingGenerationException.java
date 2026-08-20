/*
 * CopywritingGenerationException.java
 *
 * Created on 2026-08-20
 *
 * Copyright (C) 2026 Volkswagen AG, All rights reserved.
 */

package com.javatoai.copywriter.exception;

public class CopywritingGenerationException extends RuntimeException {

  public CopywritingGenerationException(String message) {
    super(message);
  }

  public CopywritingGenerationException(String message, Throwable cause) {
    super(message, cause);
  }
}
