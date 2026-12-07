package com.github.warrockhali.guardrails.fixtures.gr8;

/** 엔티티가 아닌 클래스의 setter는 대상이 아니다. */
public class SettingsForm {

  private String theme;

  public void setTheme(String theme) {
    this.theme = theme;
  }
}
