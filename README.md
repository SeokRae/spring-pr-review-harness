# spring-pr-review-harness

Java/Spring Boot PR을 **4명의 AI 에이전트가 동시에 리뷰**하는 [Claude Code](https://claude.com/claude-code) 하네스 데모입니다.

정적분석·보안·설계 3개 관점이 같은 diff를 병렬로 검토하고, 서로 발견을 교차 공유한 뒤, 리팩터링 에이전트가 구체적인 patch를 제안합니다. 혼자서는 놓치기 쉬운 **교차 도메인 버그**(예: SQL 인젝션이면서 동시에 성능 문제인 코드)를 잡아내는 것이 목표입니다.

> 원작: 황민호, 『하네스 엔지니어링 with 클로드 코드』(한빛미디어, 2026) **11장 코드 리뷰 자동화 팀**의 Java/Spring Boot 이식판입니다. 원작은 TypeScript/Next.js 기준이며, 이 저장소는 그 패턴을 그대로 Java 생태계 도구(Maven, Spring)로 옮겼습니다.

## 팀 구성

| 에이전트 | 모델 | 역할 |
|---|---|---|
| [`static-analyzer`](.claude/agents/static-analyzer.md) | Haiku | 컴파일 에러·계층 위반 후보·중복 코드 (규칙 기반, 읽기 전용) |
| [`security-auditor`](.claude/agents/security-auditor.md) | Sonnet | SQL 인젝션(CWE-89)·인가 누락·시크릿 하드코딩 (읽기 전용) |
| [`design-reviewer`](.claude/agents/design-reviewer.md) | Opus | Controller→Repository 직접 호출, Entity 노출 등 계층 위반 (읽기 전용) |
| [`refactorer`](.claude/agents/refactorer.md) | Opus | 세 리뷰어의 발견을 받아 patch 생성 (`_workspace/patches/*.diff`에만 Edit 허용, 자동 커밋 금지) |

오케스트레이터는 [`.claude/skills/pr-review-team/SKILL.md`](.claude/skills/pr-review-team/SKILL.md) 하나입니다. 리더 역할은 별도 에이전트 없이 클로드 코드 세션 자체가 맡습니다 — 팀 구성·작업 배치·결과 통합만 하고 리뷰는 한 줄도 직접 쓰지 않습니다.

## 사용법

1. 이 저장소를 clone하고 Claude Code로 엽니다.
2. 리뷰하고 싶은 PR이 있는 상태에서 세션에 입력합니다:
   ```
   PR #3 리뷰해줘
   ```
3. `pr-review-team` 스킬이 자동으로 트리거되어 4개 에이전트가 병렬로 작업합니다.
4. 결과는 `_workspace/review_report.md`에 저장되고, 동시에 `gh pr comment`로 PR에 게시됩니다.

### 요구 사항

- [GitHub CLI(`gh`)](https://cli.github.com/) 인증 완료 (`gh auth status`)
- 샘플 앱을 직접 빌드해보려면: Java 17+, `sample-app/mvnw`(Maven Wrapper 포함 — 별도 Maven 설치 불필요)

## 실제 동작 예시

이 저장소의 [`sample-app/`](sample-app/)에 의도적으로 버그 4개를 심은 실제 PR을 열어 두었습니다. 리뷰 결과는 PR 코멘트에서 확인할 수 있습니다.

## 내 프로젝트로 이식하기

1. `.claude/agents/*.md` 4개와 `.claude/skills/pr-review-team/` 디렉터리를 그대로 복사합니다.
2. 각 에이전트 파일의 "작업 원칙"·"입력/출력 프로토콜"에 나오는 도구 명령(`./mvnw -q compile` 등)을 자기 프로젝트의 빌드 도구에 맞게 바꿉니다. 예: Gradle이면 `./gradlew compileJava`, Node.js/TypeScript면 원작 11장의 `tsc --noEmit`·`eslint`로 되돌립니다.
3. `CLAUDE.md`에 아래 4줄을 프로젝트 컨벤션에 맞춰 추가합니다.
   ```
   ## 하네스: pr-review
   **목표:** ...
   **트리거:** PR 리뷰 요청 시 `pr-review-team` 스킬을 사용하라.
   **변경 이력:** | 날짜 | 변경 내용 | 대상 | 사유 |
   ```
4. `security-auditor.md`의 취약점 패턴(SQL 인젝션, 인가 누락 등)을 자기 스택에 맞는 규칙으로 조정합니다.

## 설계 원칙 (원작 11장에서 그대로 가져온 것)

- **리뷰어 3인은 Edit 권한이 없습니다.** 코드를 직접 고치면 검증되지 않은 거짓 양성이 그대로 커밋되기 때문입니다. 수정은 오직 `refactorer`가 `_workspace/patches/*.diff` 파일로만 제안합니다.
- **팀원끼리 직접 통신합니다.** 리더를 거치지 않고 `SendMessage`로 교차 발견을 주고받습니다 — 모든 메시지가 리더를 경유하면 팬아웃이 순차 파이프라인으로 퇴행합니다.
- **재시도에는 상한이 있습니다.** refactorer의 생성-검증 루프는 최대 3회, 초과 시 자동 처리를 멈추고 사람에게 넘깁니다.
- **자동 커밋은 절대 하지 않습니다.** patch는 사람이 검토 후 직접 적용·커밋합니다.

## 라이선스

MIT
