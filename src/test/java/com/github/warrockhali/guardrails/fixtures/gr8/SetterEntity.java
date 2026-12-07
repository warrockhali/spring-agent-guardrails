package com.github.warrockhali.guardrails.fixtures.gr8;

import jakarta.persistence.Entity;

/** Lombok @Data·@Setter가 만드는 것과 같은 public setter가 있는 엔티티. */
@Entity
public class SetterEntity {

  private String name;
  private int age;

  public void setName(String name) {
    this.name = name;
  }

  public SetterEntity setAge(int age) {
    this.age = age;
    return this;
  }
}
