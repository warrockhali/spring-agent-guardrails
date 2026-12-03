package com.github.warrockhali.guardrails.fixtures.gr1;

public class AnotherBadController {
  public String get(MemberRepository memberRepository) {
    return memberRepository.findName(1L);
  }
}
