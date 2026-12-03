package com.github.warrockhali.guardrails.fixtures.gr2;

import org.springframework.beans.factory.annotation.Autowired;

public class FieldInjected {
  @Autowired private Object dependency;
}
