# spring-pr-review-harness

## 하네스: pr-review

**목표:** Java/Spring Boot PR을 static-analyzer·security-auditor·design-reviewer 3인이
동시에 리뷰하고 refactorer가 patch를 제안하는 4-에이전트 팬아웃 팀.

**트리거:** PR 리뷰·코드 리뷰 요청 시 `pr-review-team` 스킬을 사용하라. 단순 코드 질문은
직접 응답 가능.

**변경 이력:**

| 날짜 | 변경 내용 | 대상 | 사유 |
|---|---|---|---|
| 2026-07-29 | 초기 구성 — 4 에이전트 + pr-review-team 스킬 | 전체 | 최초 구현 |

## 참고

- 원작: 황민호, 『하네스 엔지니어링 with 클로드 코드』(한빛미디어, 2026) 11장 코드 리뷰 자동화 팀
- 이 저장소는 위 패턴의 Java/Spring Boot 이식판 데모입니다.
