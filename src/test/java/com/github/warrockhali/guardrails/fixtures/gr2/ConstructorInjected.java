package com.github.warrockhali.guardrails.fixtures.gr2;

import org.springframework.beans.factory.annotation.Autowired;

public class ConstructorInjected {
  private final Object dependency;

  @Autowired
  public ConstructorInjected(Object dependency) {
    this.dependency = dependency;
  }
}
