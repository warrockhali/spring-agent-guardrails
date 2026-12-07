package com.github.warrockhali.guardrails;

import static com.tngtech.archunit.core.domain.properties.CanBeAnnotated.Predicates.annotatedWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaAnnotation;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.domain.properties.CanBeAnnotated;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.library.GeneralCodingRules;
import java.util.List;

/**
 * 1단계 가드레일 규칙 모음.
 *
 * <p>규칙마다 {@link GuardrailRule}을 돌려준다. 실패하면 {@code [GR-n] 규칙} 다음에 위반 목록과 "왜·대신" 안내가 붙는다.
 * 제품 코드만 검사하려면 {@code ImportOption.DoNotIncludeTests}로 클래스를 가져온다.
 */
public final class GuardrailRules {

  private static final String WIKI_STANDARDS =
      "https://github.com/warrockhali/llm-wiki/blob/main/wiki/standards/";

  static final String JPA_ENTITY = "jakarta.persistence.Entity";
  static final String JPA_MAPPED_SUPERCLASS = "jakarta.persistence.MappedSuperclass";

  private GuardrailRules() {}

  /** 규칙 전체를 GR 번호 순서로 돌려준다. */
  public static List<GuardrailRule> all(GuardrailsConfig config) {
    return List.of(
        controllersShouldNotUseRepositories(config),
        noFieldInjection(config),
        noStandardStreams(),
        noJavaxPersistence(),
        noThreadSleep(),
        dtosShouldBeRecords(config),
        domainShouldNotDependOnServicesOrControllers(config),
        entitiesShouldNotHaveSetters());
  }

  /** GR-1. Controller에서 Repository를 직접 사용하지 않는다. */
  public static GuardrailRule controllersShouldNotUseRepositories(GuardrailsConfig config) {
    ArchRule rule =
        noClasses()
            .that(config.controllers())
            .should()
            .dependOnClassesThat(config.repositories())
            .as("[GR-1] Controller는 Repository를 직접 사용하지 않는다")
            .allowEmptyShould(true);
    return new GuardrailRule(
        rule,
        "GR-1",
        "Controller가 Repository를 직접 쓰면 트랜잭션 경계와 비즈니스 규칙이 Controller로 흩어지고, 같은 조회·저장 로직이 여러"
            + " Controller에 복사된다.",
        "필요한 동작을 Service 메서드로 만들고 Controller는 Service만 호출한다. 응답은 Service가 돌려준 값이나 DTO로 만든다.",
        null);
  }

  /** GR-2. 필드 주입(예: {@code @Autowired} 필드)을 쓰지 않는다. */
  public static GuardrailRule noFieldInjection(GuardrailsConfig config) {
    List<String> annotations = config.fieldInjectionAnnotations();
    DescribedPredicate<JavaAnnotation<?>> injection =
        DescribedPredicate.describe(
            "any of " + annotations,
            annotation -> annotations.contains(annotation.getRawType().getName()));
    ArchRule rule =
        noFields()
            .should()
            .beAnnotatedWith(injection)
            .as("[GR-2] 필드 주입(@Autowired 필드)을 쓰지 않는다")
            .allowEmptyShould(true);
    return new GuardrailRule(
        rule,
        "GR-2",
        "필드 주입은 의존성이 생성자에 드러나지 않아 테스트에서 객체를 직접 만들 수 없고, 필드를 final로 둘 수 없으며, 의존성이"
            + " 늘어나도 눈에 띄지 않는다.",
        "의존성을 private final 필드로 두고 생성자로 받는다. Lombok @RequiredArgsConstructor를 쓰거나 생성자를 직접 쓴다."
            + " 생성자가 하나면 @Autowired도 필요 없다.",
        null);
  }

  /** GR-3. {@code System.out}·{@code System.err}·{@code printStackTrace()}를 쓰지 않는다. */
  public static GuardrailRule noStandardStreams() {
    ArchRule rule =
        noClasses()
            .should(GeneralCodingRules.ACCESS_STANDARD_STREAMS)
            .as("[GR-3] System.out·System.err·printStackTrace()를 쓰지 않는다")
            .allowEmptyShould(true);
    return new GuardrailRule(
        rule,
        "GR-3",
        "표준 출력은 로그 레벨·형식·수집 설정을 따르지 않아 운영 로그에서 빠지거나 다른 출력과 섞인다. printStackTrace()는 예외를"
            + " 표준 에러로만 흘려 원인 추적이 어렵다.",
        "SLF4J 로거를 쓴다(Lombok @Slf4j 또는 LoggerFactory.getLogger). 예외는 log.error(\"설명\", e)처럼 예외 객체를 마지막"
            + " 인자로 넘긴다.",
        null);
  }

  /** GR-4. {@code javax.persistence} 대신 {@code jakarta.persistence}를 쓴다. */
  public static GuardrailRule noJavaxPersistence() {
    ArchRule rule =
        noClasses()
            .should()
            .dependOnClassesThat()
            .resideInAPackage("javax.persistence..")
            .as("[GR-4] javax.persistence 대신 jakarta.persistence를 쓴다")
            .allowEmptyShould(true);
    return new GuardrailRule(
        rule,
        "GR-4",
        "Spring Boot 3부터 JPA는 Jakarta EE 패키지(jakarta.persistence)를 쓴다. javax.persistence는 Boot 2.x 시절 코드라 섞어 쓰면"
            + " 매핑이 무시되거나 실행 중에 오류가 난다.",
        "import를 jakarta.persistence.*로 바꾼다. javax.persistence를 끌어오는 의존성이 있으면 Jakarta 버전으로 바꾼다.",
        WIKI_STANDARDS + "project-setup.md");
  }

  /** GR-5. 제품 코드에서 {@code Thread.sleep()}을 쓰지 않는다. */
  public static GuardrailRule noThreadSleep() {
    DescribedPredicate<JavaMethodCall> threadSleep =
        DescribedPredicate.describe(
            "Thread.sleep()",
            call ->
                call.getTargetOwner().getName().equals(Thread.class.getName())
                    && call.getName().equals("sleep"));
    ArchRule rule =
        noClasses()
            .should()
            .callMethodWhere(threadSleep)
            .as("[GR-5] 제품 코드에서 Thread.sleep()을 쓰지 않는다")
            .allowEmptyShould(true);
    return new GuardrailRule(
        rule,
        "GR-5",
        "대기로 타이밍 문제를 덮으면 원인은 남고 스레드만 묶인다. 필요한 대기 시간은 환경마다 달라 간헐적인 오류가 된다.",
        "재시도는 Spring Retry @Retryable(backoff)이나 Resilience4j, 주기 실행은 @Scheduled나 ScheduledExecutorService, 외부"
            + " 호출 속도 제한은 rate limiter를 쓴다. 테스트에서 비동기 결과를 기다릴 때는 Awaitility를 쓴다.",
        null);
  }

  /** GR-6. 이름이 DTO 접미사(기본 {@code Request}, {@code Response})로 끝나는 클래스는 record로 만든다. */
  public static GuardrailRule dtosShouldBeRecords(GuardrailsConfig config) {
    List<String> suffixes = config.dtoSuffixes();
    DescribedPredicate<JavaClass> dtos =
        DescribedPredicate.describe(
            "DTOs named *" + String.join(", *", suffixes),
            javaClass ->
                suffixes.stream().anyMatch(javaClass.getSimpleName()::endsWith)
                    && !javaClass.isInterface()
                    && !javaClass.isEnum()
                    && !javaClass.isAnnotation()
                    && !javaClass.isAnonymousClass());
    ArchRule rule =
        classes()
            .that(dtos)
            .should()
            .beAssignableTo("java.lang.Record")
            .as("[GR-6] *Request·*Response DTO는 record로 만든다")
            .allowEmptyShould(true);
    return new GuardrailRule(
        rule,
        "GR-6",
        "DTO가 가변 클래스면 요청·응답 값이 처리 중에 바뀔 수 있고, getter·setter·equals 같은 보일러플레이트가 늘어난다.",
        "public record XxxResponse(...) {}처럼 record로 바꾼다. 엔티티 변환은 정적 팩토리 from(엔티티)에 두고, 입력 검증"
            + " 어노테이션은 record 컴포넌트에 붙인다.",
        WIKI_STANDARDS + "dto.md");
  }

  /** GR-7. domain은 service·controller에 의존하지 않는다. */
  public static GuardrailRule domainShouldNotDependOnServicesOrControllers(
      GuardrailsConfig config) {
    ArchRule rule =
        noClasses()
            .that(config.domain())
            .should()
            .dependOnClassesThat(config.services().or(config.controllers()))
            .as("[GR-7] domain은 service·controller에 의존하지 않는다")
            .allowEmptyShould(true);
    return new GuardrailRule(
        rule,
        "GR-7",
        "도메인 모델이 바깥 계층을 알면 계층 사이에 순환이 생기고, 도메인을 단독으로 테스트하거나 재사용할 수 없다.",
        "도메인에 필요한 값은 메서드 인자로 받는다. 도메인이 바깥에 알려야 하는 일은 도메인 이벤트나 domain 패키지 안의"
            + " 인터페이스로 표현하고, 구현은 service 쪽에 둔다.",
        null);
  }

  /**
   * GR-8. JPA 엔티티({@code @Entity}·{@code @MappedSuperclass})에 public setter를 두지 않는다.
   *
   * <p>이름이 {@code set} 다음 대문자로 시작하는 인스턴스 메서드를 setter로 본다. Lombok {@code @Setter}·{@code @Data}가 만든
   * 메서드도 바이트코드에 있으므로 잡힌다. 반환형은 보지 않는다.
   */
  public static GuardrailRule entitiesShouldNotHaveSetters() {
    DescribedPredicate<CanBeAnnotated> entities =
        annotatedWith(JPA_ENTITY).or(annotatedWith(JPA_MAPPED_SUPERCLASS)).as("JPA entities");
    ArchRule rule =
        methods()
            .that()
            .areDeclaredInClassesThat(entities)
            .and()
            .areNotStatic()
            .and()
            .haveNameMatching("set[A-Z].*")
            .should()
            .notBePublic()
            .as("[GR-8] JPA 엔티티에 public setter를 두지 않는다")
            .allowEmptyShould(true);
    return new GuardrailRule(
        rule,
        "GR-8",
        "public setter가 있으면 어느 계층에서든 엔티티 상태를 바꿀 수 있어 변경 지점을 추적할 수 없고, 엔티티가 자기 불변식을"
            + " 지킬 수 없다. 변경 감지(dirty checking)로 그대로 DB에 반영되므로 의도하지 않은 UPDATE가 나간다.",
        "@Setter·@Data를 지우고 @Getter만 둔다. 값 변경은 changeEmail(...)·cancel()처럼 의도가 드러나는 메서드로 만들고 그 안에서"
            + " 검증한다. 생성은 생성자나 정적 팩토리로 하고, JPA용 기본 생성자는 protected로 둔다. Hibernate는 필드 접근(@Id를"
            + " 필드에 붙임)이면 setter가 필요 없다.",
        WIKI_STANDARDS + "jpa-entity.md");
  }
}
