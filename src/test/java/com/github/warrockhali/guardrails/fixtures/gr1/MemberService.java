package com.github.warrockhali.guardrails.fixtures.gr1;

public class MemberService {
  private final MemberRepository memberRepository;

  public MemberService(MemberRepository memberRepository) {
    this.memberRepository = memberRepository;
  }

  public String name(long id) {
    return memberRepository.findName(id);
  }
}
