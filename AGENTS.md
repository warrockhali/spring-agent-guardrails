# AGENTS.md

이 저장소는 Java·Spring Boot 프로젝트에 공통으로 붙이는 **아키텍처 가드레일 라이브러리**다.
AI 에이전트가 코드를 짤 때 반복하는 실수를 ArchUnit 테스트로 막는다.

## 역할

| 저장소 | 맡는 일 |
|---|---|
| [llm-wiki](https://github.com/warrockhali/llm-wiki) | 무엇을 골랐고 왜 골랐는지 기록한다 (표준·ADR). 읽혀야 효과가 있다 |
| 이 저장소 | 어기면 빌드를 실패시킨다. 에이전트가 읽지 않아도 막는다 |

- 규칙은 사용자 지시나 에이전트의 반복 실수에서 나온다. 위키에 근거가 없어도 된다.
- 위키에 근거 표준이 있는 규칙은 실패 메시지와 README에 그 링크를 단다.
- 코딩 표준·결정의 내용을 이 저장소에 옮겨 적지 않는다. 링크로 대신한다.

## 규칙을 만들 때

- 규칙 본체는 Spring에 의존하지 않는 순수 ArchUnit으로 만든다. Spring 타입은 클래스 이름 문자열로 비교한다.
- 패키지 위치·역할 판별 기준은 프로젝트마다 다르므로 설정으로 받는다.
- 실패 메시지는 한글로 쓰고 `[GR-n] 규칙 / 왜 / 대신`을 담는다. 에이전트가 다른 문서를 열지 않고 고칠 수 있어야 한다.
- 규칙마다 위반 픽스처와 정상 픽스처 테스트를 둔다.

## 검증

- `./gradlew build`가 통과하기 전에는 push하지 않는다.

## Git

- 커밋·브랜치·PR·이슈는 [llm-wiki 커밋·브랜치·PR·이슈 표준](https://github.com/warrockhali/llm-wiki/blob/main/wiki/standards/git-conventions.md)을 따른다.
- `main`에 직접 push하지 않는다. 이슈 → `<type>/<이슈번호>-<english-slug>` 브랜치 → PR → squash merge.
- 버전 규칙은 README의 "버전 규칙"을 따른다. 태그는 `main`에 병합된 커밋에만 붙인다.
