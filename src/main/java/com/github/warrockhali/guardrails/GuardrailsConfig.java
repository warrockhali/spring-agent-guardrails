package com.github.warrockhali.guardrails;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import java.util.List;
import java.util.Objects;

/**
 * 프로젝트마다 다른 역할(controller·repository·service·domain) 판별 기준.
 *
 * <p>계층형 구조(패키지로 구분)와 도메인형 구조(이름 접미사로 구분)를 모두 표현할 수 있도록, 역할마다 ArchUnit {@link
 * DescribedPredicate}를 받는다. 기본값은 {@link #defaults()}를 본다.
 */
public final class GuardrailsConfig {

  static final String SPRING_AUTOWIRED = "org.springframework.beans.factory.annotation.Autowired";
  static final String SPRING_DATA_REPOSITORY = "org.springframework.data.repository.Repository";

  private final DescribedPredicate<JavaClass> controllers;
  private final DescribedPredicate<JavaClass> repositories;
  private final DescribedPredicate<JavaClass> services;
  private final DescribedPredicate<JavaClass> domain;
  private final List<String> dtoSuffixes;
  private final List<String> fieldInjectionAnnotations;

  private GuardrailsConfig(Builder builder) {
    this.controllers = builder.controllers;
    this.repositories = builder.repositories;
    this.services = builder.services;
    this.domain = builder.domain;
    this.dtoSuffixes = List.copyOf(builder.dtoSuffixes);
    this.fieldInjectionAnnotations = List.copyOf(builder.fieldInjectionAnnotations);
  }

  /**
   * 기본 설정.
   *
   * <ul>
   *   <li>controller: 이름이 {@code Controller}로 끝나는 클래스
   *   <li>repository: 이름이 {@code Repository}로 끝나거나 Spring Data {@code Repository}를 상속한 타입 (Spring
   *       자체 타입 제외)
   *   <li>service: 이름이 {@code Service}로 끝나는 클래스
   *   <li>domain: {@code ..domain..} 패키지
   *   <li>DTO 접미사: {@code Request}, {@code Response}
   *   <li>필드 주입 어노테이션: {@code @Autowired}
   * </ul>
   */
  public static GuardrailsConfig defaults() {
    return builder().build();
  }

  public static Builder builder() {
    return new Builder();
  }

  public DescribedPredicate<JavaClass> controllers() {
    return controllers;
  }

  public DescribedPredicate<JavaClass> repositories() {
    return repositories;
  }

  public DescribedPredicate<JavaClass> services() {
    return services;
  }

  public DescribedPredicate<JavaClass> domain() {
    return domain;
  }

  public List<String> dtoSuffixes() {
    return dtoSuffixes;
  }

  public List<String> fieldInjectionAnnotations() {
    return fieldInjectionAnnotations;
  }

  /** {@link GuardrailsConfig} 빌더. 지정하지 않은 항목은 기본값을 쓴다. */
  public static final class Builder {

    private DescribedPredicate<JavaClass> controllers = simpleNameEndingWith("Controller");
    private DescribedPredicate<JavaClass> repositories =
        simpleNameEndingWith("Repository")
            .or(assignableTo(SPRING_DATA_REPOSITORY))
            .and(resideOutsideOfPackage("org.springframework.."))
            .as("repositories");
    private DescribedPredicate<JavaClass> services = simpleNameEndingWith("Service");
    private DescribedPredicate<JavaClass> domain = resideInAnyPackage("..domain..");
    private List<String> dtoSuffixes = List.of("Request", "Response");
    private List<String> fieldInjectionAnnotations = List.of(SPRING_AUTOWIRED);

    private Builder() {}

    public Builder controllers(DescribedPredicate<JavaClass> controllers) {
      this.controllers = Objects.requireNonNull(controllers);
      return this;
    }

    public Builder repositories(DescribedPredicate<JavaClass> repositories) {
      this.repositories = Objects.requireNonNull(repositories);
      return this;
    }

    public Builder services(DescribedPredicate<JavaClass> services) {
      this.services = Objects.requireNonNull(services);
      return this;
    }

    public Builder domain(DescribedPredicate<JavaClass> domain) {
      this.domain = Objects.requireNonNull(domain);
      return this;
    }

    public Builder dtoSuffixes(String... suffixes) {
      this.dtoSuffixes = List.of(suffixes);
      return this;
    }

    /** 필드 주입으로 볼 어노테이션의 전체 이름. 예: {@code jakarta.inject.Inject} */
    public Builder fieldInjectionAnnotations(String... annotationNames) {
      this.fieldInjectionAnnotations = List.of(annotationNames);
      return this;
    }

    public GuardrailsConfig build() {
      return new GuardrailsConfig(this);
    }
  }
}
