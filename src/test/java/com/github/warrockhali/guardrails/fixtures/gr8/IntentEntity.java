package com.github.warrockhali.guardrails.fixtures.gr8;

import jakarta.persistence.Entity;

/** 상태를 의도가 드러나는 메서드로만 바꾸는 엔티티. */
@Entity
public class IntentEntity {

  private String email;
  private boolean settled;

  protected IntentEntity() {}

  public IntentEntity(String email) {
    this.email = email;
  }

  public static IntentEntity setUpForTest() {
    return new IntentEntity("test@example.com");
  }

  public String getEmail() {
    return email;
  }

  public void changeEmail(String email) {
    this.email = email;
  }

  public void settle() {
    this.settled = true;
  }

  protected void setEmail(String email) {
    this.email = email;
  }
}
