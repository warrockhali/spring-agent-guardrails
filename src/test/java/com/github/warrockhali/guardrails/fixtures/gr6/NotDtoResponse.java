package com.github.warrockhali.guardrails.fixtures.gr6;

/** 인터페이스·enum은 DTO 규칙 대상이 아니다. */
public interface NotDtoResponse {
  enum StatusResponse {
    OK
  }
}
