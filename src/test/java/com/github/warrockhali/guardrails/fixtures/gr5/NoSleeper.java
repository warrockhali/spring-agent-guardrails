package com.github.warrockhali.guardrails.fixtures.gr5;

public class NoSleeper {
  public String name() {
    return Thread.currentThread().getName();
  }
}
