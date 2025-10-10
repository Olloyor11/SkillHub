package com.skillhub.skillhub.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class NotFoundException extends RuntimeException {

  public NotFoundException(String field, List<String> values) {
    super(buildMessage(field, values));
  }

  public NotFoundException(String message) {
    super(message);
  }

  private static String buildMessage(String field, List<String> values) {
    String valueString = values == null || values.isEmpty()
            ? "unknown"
            : String.join(",", values);
    return String.format("Resource not found for %s: %s", field, valueString);
  }
}
