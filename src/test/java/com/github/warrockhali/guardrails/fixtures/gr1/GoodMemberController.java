package com.github.warrockhali.guardrails.fixtures.gr1;

public class GoodMemberController {
  private final MemberService memberService;

  public GoodMemberController(MemberService memberService) {
    this.memberService = memberService;
  }

  public String get(long id) {
    return memberService.name(id);
  }
}
