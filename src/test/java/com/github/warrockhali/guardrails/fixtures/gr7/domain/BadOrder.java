package com.github.warrockhali.guardrails.fixtures.gr7.domain;

import com.github.warrockhali.guardrails.fixtures.gr7.service.OrderService;

public class BadOrder {
  public void place(OrderService orderService) {
    orderService.place();
  }
}
