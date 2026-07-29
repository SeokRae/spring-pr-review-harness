---
name: pr-review-team
description: >-
  Java/Spring Boot PR을 static-analyzer(정적분석)·security-auditor(보안)·
  design-reviewer(설계) 3인이 동시에 리뷰하고, refactorer가 발견을 받아 patch를
  제안한 뒤 통합 리포트를 PR에 코멘트로 게시한다. "PR 리뷰해줘", "코드 리뷰해줘",
  "이 PR 리뷰", "리뷰 팀 실행" 요청 시 사용. 단순 코드 질문("이 함수 뭐하는 거야")은
  이 스킬 없이 직접 응답한다.
allowed-tools: Agent, SendMessage, TaskCreate, TaskList, Read, Write, Bash
---

# PR Review Team

Java/Spring Boot PR diff를 4명(static-analyzer·security-auditor·design-reviewer·
refactorer)이 협업해 리뷰하는 오케스트레이터. 리더(나 자신)는 팀 구성·작업 배치·
결과 통합만 하고, 리뷰는 한 줄도 직접 쓰지 않는다.

## 입력

사용자 요청에서 PR 번호를 파악한다. 명시하지 않았으면 `gh pr list`로 열려 있는
PR을 확인하고 사용자에게 확인한다.

## Phase 0. 입력 수집

```bash
gh pr diff {N} > _workspace/input/pr-{N}.diff
gh pr view {N} --json files --jq '.files[].path' > _workspace/input/pr-{N}-files.txt
```

diff가 비어 있으면 "리뷰할 변경 사항이 없습니다"로 즉시 종료.

## Phase 1. 팀 스폰 (팬아웃)

**단일 메시지에서** `Agent` 도구로 3개의 리뷰어를 동시에, 백그라운드로 스폰한다
(순차 호출 금지 — 팬아웃이 파이프라인으로 퇴행하는 가장 흔한 실수).

각 Agent 호출의 prompt에 반드시 포함:
- `.claude/agents/{name}.md`에 정의된 역할을 수행하라는 지시
- 입력 경로: `_workspace/input/pr-{N}.diff`
- 출력 경로: 각 에이전트 정의의 "입력/출력 프로토콜" 섹션에 명시된 파일
- "발견 사항을 다른 팀원에게 알릴 때는 SendMessage로 이름을 지정해 직접 보내라
  (나에게 보고하지 말 것)"

| Agent 이름 | subagent_type/model | 역할 파일 |
|---|---|---|
| static-analyzer | haiku | `.claude/agents/static-analyzer.md` |
| security-auditor | sonnet | `.claude/agents/security-auditor.md` |
| design-reviewer | opus | `.claude/agents/design-reviewer.md` |

## Phase 2. 작업 등록

`TaskCreate`로 4개 작업을 등록한다 (refactorer는 앞 3개에 의존):

1. "정적 분석" — static-analyzer 담당
2. "보안 감사" — security-auditor 담당
3. "설계 검토" — design-reviewer 담당
4. "리팩터링 제안" — refactorer 담당, 1·2·3 완료 후 시작

## Phase 3~4. 팬아웃 대기 + refactorer 생성-검증

3개 리뷰어가 서로 `SendMessage`로 교차 발견을 주고받으며 각자 작업한다 (리더는
개입하지 않는다). 3개 리포트(`_workspace/review/01~03_*.md`)가 모두 완료되면,
`refactorer`를 Agent 도구로 스폰해 세 리포트를 입력으로 patch를 생성하게 한다.
refactorer가 static-analyzer에게 재검증을 요청하면(SendMessage), static-analyzer는
`./mvnw -q compile`로 patch 적용 여부와 무관하게 원본 diff 기준 검증만 수행한다
(patch를 직접 적용하지 않는다 — 검증은 patch 내용을 읽고 판단).

**루프 상한**: refactorer의 재시도는 최대 3회. 초과 시 "자동 수정 한계 도달"
플래그를 달고 계속 진행한다 — 여기서 팀 전체를 막지 않는다.

## Phase 5. 통합 및 게시

네 리포트를 읽어 병합한다:

```bash
cat _workspace/review/01_static.md _workspace/review/02_security.md \
    _workspace/review/03_design.md _workspace/review/04_refactor.md \
    > /dev/null  # 실제로는 Read 도구로 각각 읽어 아래 규칙으로 재구성한다
```

병합 규칙:
1. P0(머지 차단) → P1(권장) → P2(후속) 순서로 재배열
2. 같은 원인의 중복 발견은 하나로 합치되, 어느 에이전트가 발견했는지는 남긴다
3. **교차 도메인 버그**(2개 이상 에이전트가 다른 관점으로 같은 코드를 지목)는
   P0 상단에 별도로 표시 — 이 하네스의 핵심 가치이므로 눈에 띄게 둔다
4. refactorer가 만든 patch 경로(`_workspace/patches/*.diff`)를 각 항목에 링크

`_workspace/review_report.md`로 저장한 뒤 게시한다:

```bash
gh pr comment {N} -F _workspace/review_report.md
```

## 종료 조건

- 게시 완료 → 사용자에게 "P0 N건, P1 N건, 교차 도메인 버그 N건, 전체 리포트:
  `_workspace/review_report.md`" 3줄로 요약 보고
- `_workspace/`는 삭제하지 않는다 (사후 감사용 보존)

## 에러 핸들링

- 리뷰어 1명 실패 → 같은 역할로 1회 재시도
- 2명 이상 실패 → 중단하고 사용자에게 원인 보고 (부분 결과는 `_workspace/`에 유지)
- `gh` 인증 실패/PR 없음 → 즉시 사용자에게 알리고 종료 (임의 우회 금지)

## 재실행 지침

"다시 리뷰해줘", "재실행", "업데이트된 PR 리뷰"에도 이 스킬을 사용한다. 기존
`_workspace/review/*.md`가 있으면 새로 덮어쓰되, 이전 결과와 달라진 점을
`review_report.md` 상단에 한 줄로 요약한다.
