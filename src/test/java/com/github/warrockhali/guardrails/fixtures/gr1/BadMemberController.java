package com.github.warrockhali.guardrails.fixtures.gr1;

public class BadMemberController {
  private final MemberRepository memberRepository;

  public BadMemberController(MemberRepository memberRepository) {
    this.memberRepository = memberRepository;
  }

  public String get(long id) {
    return memberRepository.findName(id);
  }
}
