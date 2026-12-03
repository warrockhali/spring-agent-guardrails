package com.github.warrockhali.guardrails;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.EvaluationResult;
import com.tngtech.archunit.library.freeze.FreezingArchRule;
import java.util.Objects;

/**
 * 실패 메시지에 "왜·대신"을 덧붙이는 {@link ArchRule}.
 *
 * <p>규칙 설명({@link #getDescription()})은 {@code [GR-n] 규칙} 한 줄로 고정한다. 동결 저장소는 규칙 설명을 키로 쓰므로, 안내
 * 문구를 고쳐도 저장소가 끊기지 않게 하기 위해서다. 안내 문구는 검사가 실패할 때만 메시지 끝에 붙는다.
 */
public final class GuardrailRule implements ArchRule {

  private static final String FOOTER =
      "규칙을 끄거나 동결 저장소(archunit_store)에 위반을 추가해 통과시키지 않는다. 위의 '대신'대로 코드를 고친다.";

  private final ArchRule delegate;
  private final String id;
  private final String why;
  private final String instead;
  private final String reference;

  GuardrailRule(ArchRule delegate, String id, String why, String instead, String reference) {
    this.delegate = Objects.requireNonNull(delegate);
    this.id = id;
    this.why = why;
    this.instead = instead;
    this.reference = reference;
  }

  /** 규칙 ID. 예: {@code GR-1} */
  public String id() {
    return id;
  }

  /** 실패 메시지 끝에 붙는 안내 문구. */
  public String guidance() {
    StringBuilder text = new StringBuilder().append("왜: ").append(why).append('\n');
    text.append("대신: ").append(instead).append('\n');
    if (reference != null) {
      text.append("근거: ").append(reference).append('\n');
    }
    return text.append(FOOTER).toString();
  }

  /**
   * 기존 위반을 동결한 규칙을 돌려준다. 동결 저장소에 없는 새 위반만 실패한다.
   *
   * <p>저장소 위치와 생성 허용 여부는 프로젝트의 {@code archunit.properties}로 정한다.
   */
  public GuardrailRule frozen() {
    return wrap(FreezingArchRule.freeze(delegate));
  }

  @Override
  public void check(JavaClasses classes) {
    EvaluationResult result = evaluate(classes);
    try {
      ArchRule.Assertions.assertNoViolation(result);
    } catch (AssertionError e) {
      throw new AssertionError(e.getMessage() + "\n\n" + guidance());
    }
  }

  @Override
  public EvaluationResult evaluate(JavaClasses classes) {
    return delegate.evaluate(classes);
  }

  @Override
  public String getDescription() {
    return delegate.getDescription();
  }

  @Override
  public GuardrailRule because(String reason) {
    return wrap(delegate.because(reason));
  }

  @Override
  public GuardrailRule allowEmptyShould(boolean allowEmptyShould) {
    return wrap(delegate.allowEmptyShould(allowEmptyShould));
  }

  @Override
  public GuardrailRule as(String newDescription) {
    return wrap(delegate.as(newDescription));
  }

  @Override
  public String toString() {
    return getDescription();
  }

  private GuardrailRule wrap(ArchRule rule) {
    return new GuardrailRule(rule, id, why, instead, reference);
  }
}
