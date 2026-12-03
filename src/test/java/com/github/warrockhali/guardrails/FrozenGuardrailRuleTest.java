package com.github.warrockhali.guardrails;

import static com.github.warrockhali.guardrails.GuardrailRulesTest.importClasses;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.warrockhali.guardrails.fixtures.gr1.AnotherBadController;
import com.github.warrockhali.guardrails.fixtures.gr1.BadMemberController;
import com.tngtech.archunit.ArchConfiguration;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FrozenGuardrailRuleTest {

  @TempDir Path store;

  @AfterEach
  void resetConfiguration() {
    ArchConfiguration.get().reset();
  }

  private void useStore(boolean allowCreation) {
    ArchConfiguration.get().setProperty("freeze.store.default.path", store.toString());
    ArchConfiguration.get()
        .setProperty("freeze.store.default.allowStoreCreation", String.valueOf(allowCreation));
  }

  @Test
  void existing_violations_are_frozen_and_only_new_ones_fail() {
    useStore(true);
    GuardrailRule rule =
        GuardrailRules.controllersShouldNotUseRepositories(GuardrailsConfig.defaults()).frozen();

    assertThatCode(() -> rule.check(importClasses(BadMemberController.class)))
        .doesNotThrowAnyException();

    assertThatThrownBy(
            () -> rule.check(importClasses(BadMemberController.class, AnotherBadController.class)))
        .isInstanceOf(AssertionError.class)
        .hasMessageContaining("AnotherBadController")
        .hasMessageNotContaining("BadMemberController.<init>")
        .hasMessageContaining("대신: ");
  }

  @Test
  void missing_store_fails_when_store_creation_is_not_allowed() {
    useStore(false);
    GuardrailRule rule =
        GuardrailRules.controllersShouldNotUseRepositories(GuardrailsConfig.defaults()).frozen();

    assertThatThrownBy(() -> rule.check(importClasses(BadMemberController.class)))
        .hasMessageContaining("allowStoreCreation");
  }
}
