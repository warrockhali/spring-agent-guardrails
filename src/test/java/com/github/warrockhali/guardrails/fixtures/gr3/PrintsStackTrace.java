package com.github.warrockhali.guardrails.fixtures.gr3;

public class PrintsStackTrace {
  public void run() {
    try {
      Integer.parseInt("x");
    } catch (NumberFormatException e) {
      e.printStackTrace();
    }
  }
}
