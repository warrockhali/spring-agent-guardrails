package com.github.warrockhali.guardrails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.warrockhali.guardrails.fixtures.gr1.AnotherBadController;
import com.github.warrockhali.guardrails.fixtures.gr1.BadMemberController;
import com.github.warrockhali.guardrails.fixtures.gr1.GoodMemberController;
import com.github.warrockhali.guardrails.fixtures.gr1.MemberRepository;
import com.github.warrockhali.guardrails.fixtures.gr1.MemberService;
import com.github.warrockhali.guardrails.fixtures.gr2.ConstructorInjected;
import com.github.warrockhali.guardrails.fixtures.gr2.FieldInjected;
import com.github.warrockhali.guardrails.fixtures.gr3.PrintsStackTrace;
import com.github.warrockhali.guardrails.fixtures.gr3.Quiet;
import com.github.warrockhali.guardrails.fixtures.gr3.UsesSystemErr;
import com.github.warrockhali.guardrails.fixtures.gr3.UsesSystemOut;
import com.github.warrockhali.guardrails.fixtures.gr4.JavaxEntity;
import com.github.warrockhali.guardrails.fixtures.gr4.PlainEntity;
import com.github.warrockhali.guardrails.fixtures.gr5.NoSleeper;
import com.github.warrockhali.guardrails.fixtures.gr5.Sleeper;
import com.github.warrockhali.guardrails.fixtures.gr6.ClassResponse;
import com.github.warrockhali.guardrails.fixtures.gr6.NotDtoResponse;
import com.github.warrockhali.guardrails.fixtures.gr6.RecordRequest;
import com.github.warrockhali.guardrails.fixtures.gr7.domain.BadOrder;
import com.github.warrockhali.guardrails.fixtures.gr7.domain.GoodOrder;
import com.github.warrockhali.guardrails.fixtures.gr7.service.OrderService;
import com.github.warrockhali.guardrails.fixtures.gr7.web.OrderController;
import com.github.warrockhali.guardrails.fixtures.gr8.IntentEntity;
import com.github.warrockhali.guardrails.fixtures.gr8.SetterBaseEntity;
import com.github.warrockhali.guardrails.fixtures.gr8.SetterEntity;
import com.github.warrockhali.guardrails.fixtures.gr8.SettingsForm;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class GuardrailRulesTest {

  private static final GuardrailsConfig CONFIG = GuardrailsConfig.defaults();

  static JavaClasses importClasses(Class<?>... classes) {
    return new ClassFileImporter().importClasses(classes);
  }

  static List<String> violations(GuardrailRule rule, Class<?>... classes) {
    return rule.evaluate(importClasses(classes)).getFailureReport().getDetails();
  }

  @Test
  void all_returns_every_rule_in_order() {
    assertThat(GuardrailRules.all(CONFIG))
        .extracting(GuardrailRule::id)
        .containsExactly("GR-1", "GR-2", "GR-3", "GR-4", "GR-5", "GR-6", "GR-7", "GR-8");
  }

  @Test
  void description_is_only_the_rule_title_so_freeze_store_keys_stay_stable() {
    assertThat(GuardrailRules.controllersShouldNotUseRepositories(CONFIG).getDescription())
        .isEqualTo("[GR-1] Controller는 Repository를 직접 사용하지 않는다");
  }

  @Test
  void failure_message_explains_why_and_what_to_do_instead() {
    GuardrailRule rule = GuardrailRules.controllersShouldNotUseRepositories(CONFIG);

    assertThatThrownBy(() -> rule.check(importClasses(BadMemberController.class)))
        .isInstanceOf(AssertionError.class)
        .hasMessageContaining("[GR-1] Controller는 Repository를 직접 사용하지 않는다")
        .hasMessageContaining("BadMemberController")
        .hasMessageContaining("왜: ")
        .hasMessageContaining("대신: ")
        .hasMessageContaining("동결 저장소(archunit_store)에 위반을 추가해 통과시키지 않는다");
  }

  @Test
  void rules_backed_by_a_wiki_standard_link_to_it() {
    assertThat(GuardrailRules.noJavaxPersistence().guidance())
        .contains("근거: https://github.com/warrockhali/llm-wiki/blob/main/wiki/standards/");
    assertThat(GuardrailRules.noThreadSleep().guidance()).doesNotContain("근거:");
  }

  @Test
  void rules_pass_on_modules_without_matching_classes() {
    JavaClasses onlyAnEnum = importClasses(Thread.State.class);

    GuardrailRules.all(CONFIG).forEach(rule -> assertThatCode(() -> rule.check(onlyAnEnum))
        .as(rule.id())
        .doesNotThrowAnyException());
  }

  @Nested
  class Gr1ControllersShouldNotUseRepositories {

    private final GuardrailRule rule = GuardrailRules.controllersShouldNotUseRepositories(CONFIG);

    @Test
    void flags_controller_using_repository() {
      assertThat(violations(rule, BadMemberController.class, MemberRepository.class))
          .isNotEmpty()
          .allMatch(line -> line.contains("BadMemberController"));
    }

    @Test
    void allows_controller_using_service() {
      assertThat(
              violations(
                  rule, GoodMemberController.class, MemberService.class, MemberRepository.class))
          .isEmpty();
    }

    @Test
    void repositories_can_be_selected_by_package_instead_of_name() {
      GuardrailsConfig byPackage =
          GuardrailsConfig.builder()
              .repositories(
                  com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage(
                      "..nowhere.."))
              .build();

      assertThat(
              violations(
                  GuardrailRules.controllersShouldNotUseRepositories(byPackage),
                  BadMemberController.class))
          .isEmpty();
    }
  }

  @Nested
  class Gr2NoFieldInjection {

    private final GuardrailRule rule = GuardrailRules.noFieldInjection(CONFIG);

    @Test
    void flags_autowired_field() {
      assertThat(violations(rule, FieldInjected.class)).hasSize(1);
    }

    @Test
    void allows_constructor_injection() {
      assertThat(violations(rule, ConstructorInjected.class)).isEmpty();
    }
  }

  @Nested
  class Gr3NoStandardStreams {

    private final GuardrailRule rule = GuardrailRules.noStandardStreams();

    @Test
    void flags_system_out_system_err_and_print_stack_trace() {
      assertThat(violations(rule, UsesSystemOut.class)).isNotEmpty();
      assertThat(violations(rule, UsesSystemErr.class)).isNotEmpty();
      assertThat(violations(rule, PrintsStackTrace.class)).isNotEmpty();
    }

    @Test
    void allows_code_without_standard_streams() {
      assertThat(violations(rule, Quiet.class)).isEmpty();
    }
  }

  @Nested
  class Gr4NoJavaxPersistence {

    private final GuardrailRule rule = GuardrailRules.noJavaxPersistence();

    @Test
    void flags_javax_persistence_annotation() {
      assertThat(violations(rule, JavaxEntity.class)).isNotEmpty();
    }

    @Test
    void allows_class_without_javax_persistence() {
      assertThat(violations(rule, PlainEntity.class)).isEmpty();
    }
  }

  @Nested
  class Gr5NoThreadSleep {

    private final GuardrailRule rule = GuardrailRules.noThreadSleep();

    @Test
    void flags_thread_sleep() {
      assertThat(violations(rule, Sleeper.class)).hasSize(1);
    }

    @Test
    void allows_other_thread_methods() {
      assertThat(violations(rule, NoSleeper.class)).isEmpty();
    }
  }

  @Nested
  class Gr6DtosShouldBeRecords {

    private final GuardrailRule rule = GuardrailRules.dtosShouldBeRecords(CONFIG);

    @Test
    void flags_class_dto() {
      assertThat(violations(rule, ClassResponse.class)).hasSize(1);
    }

    @Test
    void allows_record_dto_and_ignores_interfaces_and_enums() {
      assertThat(
              violations(
                  rule,
                  RecordRequest.class,
                  NotDtoResponse.class,
                  NotDtoResponse.StatusResponse.class))
          .isEmpty();
    }
  }

  @Nested
  class Gr7DomainShouldNotDependOnServicesOrControllers {

    private final GuardrailRule rule =
        GuardrailRules.domainShouldNotDependOnServicesOrControllers(CONFIG);

    @Test
    void flags_domain_depending_on_service() {
      assertThat(violations(rule, BadOrder.class, OrderService.class)).isNotEmpty();
    }

    @Test
    void allows_domain_without_outer_layer_dependencies() {
      assertThat(violations(rule, GoodOrder.class, OrderService.class, OrderController.class))
          .isEmpty();
    }
  }

  @Nested
  class Gr8EntitiesShouldNotHaveSetters {

    private final GuardrailRule rule = GuardrailRules.entitiesShouldNotHaveSetters();

    @Test
    void flags_public_setters_on_entities_and_mapped_superclasses() {
      assertThat(violations(rule, SetterEntity.class, SetterBaseEntity.class))
          .hasSize(3)
          .anyMatch(line -> line.contains("SetterEntity.setName"))
          .anyMatch(line -> line.contains("SetterEntity.setAge"))
          .anyMatch(line -> line.contains("SetterBaseEntity.setCreatedAt"));
    }

    @Test
    void allows_intent_methods_non_public_setters_and_static_factories() {
      assertThat(violations(rule, IntentEntity.class)).isEmpty();
    }

    @Test
    void ignores_setters_outside_entities() {
      assertThat(violations(rule, SettingsForm.class)).isEmpty();
    }

    @Test
    void failure_message_links_the_wiki_jpa_entity_standard() {
      assertThatThrownBy(() -> rule.check(importClasses(SetterEntity.class)))
          .hasMessageContaining("[GR-8] JPA 엔티티에 public setter를 두지 않는다")
          .hasMessageContaining("근거: https://github.com/warrockhali/llm-wiki/blob/main/wiki/standards/jpa-entity.md");
    }
  }
}
