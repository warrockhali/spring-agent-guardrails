package com.github.warrockhali.guardrails.fixtures.gr7.domain;

public class GoodOrder {
  private final long amount;

  public GoodOrder(long amount) {
    this.amount = amount;
  }

  public long amount() {
    return amount;
  }
}
