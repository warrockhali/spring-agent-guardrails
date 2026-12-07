package com.github.warrockhali.guardrails.fixtures.gr8;

import jakarta.persistence.MappedSuperclass;
import java.time.Instant;

@MappedSuperclass
public abstract class SetterBaseEntity {

  private Instant createdAt;

  public void setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
  }
}
