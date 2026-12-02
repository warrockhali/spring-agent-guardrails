# spring-agent-guardrails

Java·Spring Boot 프로젝트에 공통으로 붙이는 아키텍처 가드레일 라이브러리다.
AI 에이전트가 코드를 짤 때 반복하는 실수를 ArchUnit 테스트로 막고, 실패 메시지로 고칠 방법을 알려 준다.

- Spring에 의존하지 않는 순수 ArchUnit 라이브러리다. Spring 타입은 클래스 이름 문자열로 비교한다.
- 패키지 구조가 프로젝트마다 다르므로 역할(controller·repository·service·domain) 판별 기준을 설정으로 받는다.
- 기존 위반은 동결하고 새 위반만 실패시킬 수 있다.
- 작업 규칙: [AGENTS.md](AGENTS.md) · 표준과 결정 기록: [llm-wiki](https://github.com/warrockhali/llm-wiki)

## 규칙

| ID | 규칙 | 근거 |
|---|---|---|
| GR-1 | Controller는 Repository를 직접 사용하지 않는다 | - |
| GR-2 | 필드 주입(`@Autowired` 필드)을 쓰지 않는다 | - |
| GR-3 | `System.out`·`System.err`·`printStackTrace()`를 쓰지 않는다 | - |
| GR-4 | `javax.persistence` 대신 `jakarta.persistence`를 쓴다 | [위키: 프로젝트 기본 설정](https://github.com/warrockhali/llm-wiki/blob/main/wiki/standards/project-setup.md) |
| GR-5 | 제품 코드에서 `Thread.sleep()`을 쓰지 않는다 | - |
| GR-6 | `*Request`·`*Response` DTO는 record로 만든다 | [위키: DTO](https://github.com/warrockhali/llm-wiki/blob/main/wiki/standards/dto.md) |
| GR-7 | domain은 service·controller에 의존하지 않는다 | - |

실패하면 위반 목록 뒤에 "왜·대신"이 붙는다.

```
Architecture Violation [Priority: MEDIUM] - Rule '[GR-1] Controller는 Repository를 직접 사용하지 않는다' was violated (1 times):
Method <com.example.member.MemberController.get(long)> calls method <com.example.member.MemberRepository.findName(long)> in (MemberController.java:11)

왜: Controller가 Repository를 직접 쓰면 트랜잭션 경계와 비즈니스 규칙이 Controller로 흩어지고, ...
대신: 필요한 동작을 Service 메서드로 만들고 Controller는 Service만 호출한다. ...
규칙을 끄거나 동결 저장소(archunit_store)에 위반을 추가해 통과시키지 않는다. 위의 '대신'대로 코드를 고친다.
```

## 설치

[JitPack](https://jitpack.io/#warrockhali/spring-agent-guardrails)으로 배포한다. `<버전>`에는 태그(예: `v0.1.0`)를 쓴다.
테스트에서 `@ArchTest`를 쓰려면 같은 버전의 `archunit-junit5`도 넣는다.

Gradle (Kotlin DSL)

```kotlin
repositories {
    mavenCentral()
    maven("https://jitpack.io") {
        content { includeGroup("com.github.warrockhali") }
    }
}

dependencies {
    testImplementation("com.github.warrockhali:spring-agent-guardrails:<버전>")
    testImplementation("com.tngtech.archunit:archunit-junit5:1.5.1")
}
```

Gradle (Groovy DSL)

```groovy
repositories {
    mavenCentral()
    maven {
        url 'https://jitpack.io'
        content { includeGroup 'com.github.warrockhali' }
    }
}

dependencies {
    testImplementation 'com.github.warrockhali:spring-agent-guardrails:<버전>'
    testImplementation 'com.tngtech.archunit:archunit-junit5:1.5.1'
}
```

Maven

```xml
<repositories>
  <repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
  </repository>
</repositories>

<dependency>
  <groupId>com.github.warrockhali</groupId>
  <artifactId>spring-agent-guardrails</artifactId>
  <version>버전</version>
  <scope>test</scope>
</dependency>
<dependency>
  <groupId>com.tngtech.archunit</groupId>
  <artifactId>archunit-junit5</artifactId>
  <version>1.5.1</version>
  <scope>test</scope>
</dependency>
```

## 사용

```java
@AnalyzeClasses(packages = "com.example", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureGuardrailsTest {

    static final GuardrailsConfig CONFIG = GuardrailsConfig.defaults();

    @ArchTest static final ArchRule gr1 = GuardrailRules.controllersShouldNotUseRepositories(CONFIG);
    @ArchTest static final ArchRule gr2 = GuardrailRules.noFieldInjection(CONFIG);
    @ArchTest static final ArchRule gr3 = GuardrailRules.noStandardStreams();
    @ArchTest static final ArchRule gr4 = GuardrailRules.noJavaxPersistence();
    @ArchTest static final ArchRule gr5 = GuardrailRules.noThreadSleep();
    @ArchTest static final ArchRule gr6 = GuardrailRules.dtosShouldBeRecords(CONFIG);
    @ArchTest static final ArchRule gr7 = GuardrailRules.domainShouldNotDependOnServicesOrControllers(CONFIG);
}
```

- `ImportOption.DoNotIncludeTests`로 제품 코드만 검사한다. 테스트 코드의 `@Autowired` 필드나 `Thread.sleep()`은 대상이 아니다.
- 멀티 모듈이면 모듈마다 테스트를 두고 `packages`를 그 모듈의 패키지로 좁힌다. 해당하는 클래스가 없는 규칙(예: controller가 없는 모듈의 GR-1)은 그냥 통과한다.

### 설정

기본값(`GuardrailsConfig.defaults()`)은 다음과 같다.

| 역할 | 기본 판별 기준 |
|---|---|
| controller | 이름이 `Controller`로 끝남 |
| repository | 이름이 `Repository`로 끝나거나 Spring Data `Repository`를 상속함 (`org.springframework..` 자체 타입 제외) |
| service | 이름이 `Service`로 끝남 |
| domain | `..domain..` 패키지 |
| DTO 접미사 | `Request`, `Response` |
| 필드 주입 어노테이션 | `org.springframework.beans.factory.annotation.Autowired` |

계층형 구조처럼 패키지로 역할을 나누는 프로젝트는 ArchUnit 술어로 바꾼다.

```java
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;

static final GuardrailsConfig CONFIG = GuardrailsConfig.builder()
        .services(resideInAnyPackage("..service.."))
        .domain(resideInAnyPackage("..core.domain.."))
        .build();
```

## 기존 위반 동결

이미 있는 위반은 `.frozen()`으로 동결한다. 동결 저장소에 없는 새 위반만 실패한다.

```java
@ArchTest static final ArchRule gr1 = GuardrailRules.controllersShouldNotUseRepositories(CONFIG).frozen();
```

`src/test/resources/archunit.properties`

```properties
freeze.store.default.path=src/test/resources/archunit_store
freeze.store.default.allowStoreCreation=false
freeze.refreeze=false
```

처음 한 번만 저장소를 만든다.

1. `freeze.store.default.allowStoreCreation=true`로 바꾸고 테스트를 실행한다.
2. 다시 `false`로 되돌린다.
3. 생긴 `archunit_store/`를 커밋한다.

운영 규칙

- 위반을 고치면 테스트 실행 때 저장소에서 그 줄이 자동으로 지워진다. 그 diff는 커밋한다.
- 저장소에 위반을 손으로 추가하거나 `freeze.refreeze=true`로 새 위반을 덮지 않는다. PR에서 저장소 파일이 늘어나면 리뷰에서 막는다.
- 동결 저장소의 키는 규칙 설명(`[GR-n] ...` 한 줄)이다. 안내 문구(왜·대신)를 고쳐도 저장소는 그대로 쓸 수 있다.

## 로컬 개발

라이브러리를 고치면서 다른 프로젝트에서 바로 확인할 때는 Gradle composite build를 쓴다. `group`이 `com.github.warrockhali`라서 JitPack 좌표가 로컬 소스로 바뀐다.

```bash
./gradlew test --include-build ../spring-agent-guardrails
```

Maven 프로젝트는 `./gradlew publishToMavenLocal -Pversion=<버전>`으로 `~/.m2`에 설치한 뒤 같은 버전을 쓴다.

## 버전 규칙

[SemVer](https://semver.org/lang/ko/)를 따른다. 태그는 `main`에 병합된 커밋에만 `v<주>.<부>.<수>`로 붙인다.

| 올리는 자리 | 언제 | 쓰는 쪽 빌드 |
|---|---|---|
| 수 (`0.1.1`) | 메시지 수정, 오탐·누락 버그 수정 | 깨지지 않는다 |
| 부 (`0.2.0`) | 새 규칙 추가 (쓰는 쪽이 테스트에 넣어야 적용됨) | 깨지지 않는다 |
| 주 (`1.0.0`) | 기존 규칙을 더 엄격하게 바꾸거나 API·규칙 설명(동결 저장소 키)을 바꿈 | 깨질 수 있다 |

`1.0.0` 전에는 부 버전에서도 API가 바뀔 수 있다.

## 개발

```bash
./gradlew build
```

- Java 21로 빌드하고 Java 17 바이트코드로 컴파일한다(Boot 3.1 이상 지원).
- 규칙마다 `src/test/java/.../fixtures/grN/`에 위반·정상 픽스처를 두고 테스트한다.
