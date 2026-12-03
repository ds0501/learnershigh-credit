# API 명세: 고교학점제 이수 관리

백엔드가 그대로 구현할 수 있도록 현재 프론트 mock(frontend/src/mocks/)이 실제로 하는 동작을 적은 문서다.
PRD 8장은 이 문서의 요약이며, 상세 기준은 이 문서다. 동작을 바꾸면 이 문서, PRD 8장, mock을 함께 고친다.

- 예시는 시연 데이터(PRD 9장)로 mock을 실제로 호출한 결과를 그대로 붙인 것이다. 예시는 문서에 적힌 순서대로 호출한 결과라서, 앞 예시(과목 등록, 평가 추가 등)가 뒤 예시의 상태에 영향을 준다.
- 예시와 mock이 같은지는 테스트로 확인한다: frontend/src/mocks/contract.test.ts가 frontend/src/mocks/contractScenario.ts의 순서대로 mock을 호출해, 이 문서의 `<!-- contract:… -->` 표시가 붙은 요청 예시를 그대로 보내고 응답이 응답 예시와 키·값까지 같은지 비교한다. 이 표시는 지우지 않는다.

## 1. 공통 규칙

| 항목 | 규칙 |
|---|---|
| 경로 접두사 | `/api/student/credit` (아래 경로는 이 접두사 뒤의 경로) |
| JSON | 필드 이름은 camelCase |
| ID | 모든 ID는 문자열 (DB는 BIGINT, 응답할 때 문자열로 바꾼다) |
| 날짜 | `YYYY-MM-DD` 문자열 |
| 숫자 | 성취율·필요 평균은 반올림하지 않은 값(예: `47.85714285714286`). 화면이 정수로 반올림해 표시한다 (끝자리 오차 안내는 아래 참고) |
| 학생 | 로그인이 없어 데모 학생 1명 고정. 요청에 학생 ID를 넣지 않고, 서버가 데모 학생으로 처리한다 |
| 성공 상태 코드 | 조회·수정 200, 생성(POST) 201, 삭제 204(본문 없음) |
| 검증 오류 | `400` + `{ "message": "입력값을 확인하세요.", "fieldErrors": { "필드 이름": "오류 문구" } }`. 실패하면 아무것도 저장하지 않는다 |
| 없는 대상 | `404` + `{ "message": "과목을 찾을 수 없습니다.", "fieldErrors": {} }` (평가는 "평가를 찾을 수 없습니다.") |

- 오류 본문은 항상 `message`와 `fieldErrors`를 가진다. `fieldErrors`의 키는 요청 본문의 필드 이름이고, 화면은 그 필드 옆에 문구를 그대로 보여 준다. 404의 `fieldErrors`는 빈 객체다.
- 프론트 클라이언트(frontend/src/api/client.ts)는 2xx면 성공으로 보고, 204면 본문을 읽지 않는다. 실패하면 본문의 `message`, `fieldErrors`를 읽는다.
- 성취율은 소수 계산 결과라 끝자리에 부동소수점 오차가 있을 수 있다(예: 4.2의 음악 `78.99999999999999`). 백엔드는 이 값을 똑같이 맞추려 하지 말고, 비교할 때 허용 오차를 두거나 소수 둘째 자리까지 반올림하는 방식을 정한다(PROGRESS.md "미정").

## 2. 값(enum)과 화면 문구

### 위험 단계 `riskLevel`
| 값 | 뜻 | 화면 배지 (수강 중 과목) |
|---|---|---|
| `NORMAL` | 정상 | 수강 중 |
| `CAUTION` | 주의 (공통과목 성취율 40% 이상 50% 미만) | 주의 |
| `RISK` | 이수 위험 (출석률 미달, 또는 공통과목 성취율 40% 미만) | 이수 위험 |
| `NO_DATA` | 입력된 평가가 없음 | 미입력 |

이수 완료 과목은 `riskLevel`과 관계없이 배지가 "이수 완료"다.

### 과목 유형 `courseType`
| 값 | 화면 문구 |
|---|---|
| `COMMON` | 공통 |
| `GENERAL` | 일반선택 |
| `CAREER` | 진로선택 |
| `FUSION` | 융합선택 |
| `CREATIVE` | 창체 |
| `SPECIALIZED` | 전문교과 (2026-10-28 추가. DB catalog에만 있고 프론트는 아직 대응 안 됨 — PRD 12장 "미정") |

### 이수 상태 `status`
| 값 | 화면 문구 |
|---|---|
| `IN_PROGRESS` | 수강 중 |
| `COMPLETED` | 이수 완료 |

### 성적 표기 방식 `gradeDisplay`
| 값 | 화면 문구 |
|---|---|
| `ACHIEVEMENT_ONLY` | 성취도(A~E)만 |
| `ACHIEVEMENT_AND_RANK` | 성취도 + 5등급 함께 표기 |
| `THREE_LEVEL` | A·B·C 3단계 |

창체는 `null`. 표기 설정일 뿐 계산에는 쓰지 않는다.

### 평가 종류 `kind`
| 값 | 화면 문구 |
|---|---|
| `WRITTEN` | 지필 |
| `PERFORMANCE` | 수행 |

## 3. 응답 모양 (공통 객체)

프론트 타입: frontend/src/modules/credit/types.ts (이 장의 표와 같은 이름·필드)

### 요약 `CreditSummary` (GET /summary)
| 필드 | 타입 | 설명 |
|---|---|---|
| `graduationCredits` | number | 졸업 학점 (192) |
| `completedCredits` | number | 이수 완료 학점 |
| `inProgressCredits` | number | 수강 중 학점 |
| `remainingCredits` | number | 남은 학점 |
| `subjectCredits` | `{ earned: number, required: number }` | 교과 이수 학점 / 교과 기준(174) |
| `creativeCredits` | `{ earned: number, required: number }` | 창체 이수 학점 / 창체 기준(18) |
| `alert` | `{ riskCount: number, cautionCount: number }` | 경고 배너 (수강 중 과목만 셈) |

### 학기별 과목 `SemesterCourses` (GET /courses)
| 필드 | 타입 | 설명 |
|---|---|---|
| `gradeYear` | number | 요청한 학년 |
| `term` | number | 요청한 학기 |
| `totalCredits` | number | 그 학기 과목 학점 합 |
| `courses` | CourseItem[] | 그 학기 과목 |

### 남은 필수 과목 `RequiredCourses` (GET /required-courses)
| 필드 | 타입 | 설명 |
|---|---|---|
| `remainingCount` | number | `courses`의 개수 |
| `courses` | CourseItem[] | 이수하지 않은 공통과목 |

### 과목 `CourseItem`
GET /courses, GET /required-courses의 `courses` 항목, POST /courses와 PATCH /courses/{courseId}의 응답.

| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | string | 과목 ID |
| `name` | string | 과목명 |
| `courseType` | courseType | 과목 유형 |
| `credits` | number | 학점 |
| `status` | status | 이수 상태 |
| `achievementRate` | number \| null | 현재 성취율(%). 입력된 평가가 없으면(창체 포함) `null` |
| `riskLevel` | riskLevel | 위험 단계 |
| `requiredAverage` | number (선택) | 남은 평가에서 필요한 평균(%). `RISK`인 공통과목의 성취율이 40 미만이고 남은 반영 비율이 있을 때만 필드가 있다(5장). 없으면 필드 자체를 넣지 않는다 |

### 과목 상세 `CourseDetail`
GET /courses/{courseId}의 응답. `CourseItem`의 모든 필드에 아래를 더한다.

| 필드 | 타입 | 설명 |
|---|---|---|
| `gradeYear` | number | 학년 (1~3) |
| `term` | number | 학기 (1~2) |
| `writtenWeight` | number | 지필 반영 비율(%). 창체는 0 |
| `performanceWeight` | number | 수행 반영 비율(%). 창체는 0 |
| `assessments` | Assessment[] | 평가 목록 (등록 순서) |

### 평가 `Assessment`
| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | string | 평가 ID |
| `kind` | kind | 지필/수행 |
| `title` | string | 평가 이름 |
| `weightPercent` | number | 반영 비율(%) |
| `maxScore` | number | 만점 |
| `score` | number \| null | 득점. `null`이면 미입력(계산에서 제외) |
| `evaluatedOn` | string | 평가 날짜 YYYY-MM-DD |
| `taskId` | string \| null | 기존 수행평가 연결용. 이번 단계는 항상 `null` |

### 표준 과목 `CatalogItem`
학점은 포함하지 않는다. 학교마다 편성이 달라 과목 등록 시 항상 직접 입력한다(4.5).

| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | string | 표준 과목 ID |
| `name` | string | 과목명 |
| `subjectGroup` | string | 교과(군) |
| `courseType` | courseType | 과목 유형 |

## 4. 엔드포인트

| # | 메서드 | 경로 | 설명 |
|---|---|---|---|
| 4.1 | GET | `/summary` | 학점 현황 요약 |
| 4.2 | GET | `/courses?gradeYear=1&term=2` | 학기별 수강 과목 |
| 4.3 | GET | `/required-courses` | 남은 필수 과목 |
| 4.4 | GET | `/catalog?query=공통국어` | 표준 과목 검색 |
| 4.5 | POST | `/courses` | 과목 등록 |
| 4.6 | GET | `/courses/{courseId}` | 과목 상세(평가 목록 포함) |
| 4.7 | PATCH | `/courses/{courseId}` | 이수 상태 변경 |
| 4.8 | DELETE | `/courses/{courseId}` | 과목 삭제(평가도 함께) |
| 4.9 | POST | `/courses/{courseId}/assessments` | 평가 추가 |
| 4.10 | PUT | `/courses/{courseId}/assessments/{assessmentId}` | 평가 수정 |
| 4.11 | DELETE | `/courses/{courseId}/assessments/{assessmentId}` | 평가 삭제 |

### 4.1 GET /summary
학점 현황 요약(진행바, 교과/창체, 경고 배너).
- `completedCredits`: 이수 완료 과목 학점 합. `inProgressCredits`: 수강 중 과목 학점 합(창체 포함)
- `remainingCredits` = `graduationCredits` − `completedCredits` − `inProgressCredits` (수강 중 과목을 모두 이수한다고 가정)
- `subjectCredits.earned`: 이수 완료 과목 중 창체가 아닌 과목 학점 합. `creativeCredits.earned`: 이수 완료 창체 학점 합
- `required` 값과 `graduationCredits`는 졸업 학점 기준(credit_graduation_rule)
- `alert`: **수강 중인 과목만** 세어 `riskLevel`이 `RISK`인 수, `CAUTION`인 수

응답 200
<!-- contract:summary 200 -->
```json
{
  "graduationCredits": 192,
  "completedCredits": 32,
  "inProgressCredits": 32,
  "remainingCredits": 128,
  "subjectCredits": { "earned": 29, "required": 174 },
  "creativeCredits": { "earned": 3, "required": 18 },
  "alert": { "riskCount": 1, "cautionCount": 1 }
}
```

### 4.2 GET /courses?gradeYear=1&term=2
선택한 학기의 과목 목록. `gradeYear`(1~3), `term`(1~2) 둘 다 받는다. 그 학기에 과목이 없으면 `courses: []`, `totalCredits: 0`.
- `totalCredits`: 그 학기 과목 학점 합(이수 상태와 관계없이, 창체 포함)
- 과목 순서: 등록 순서

응답 200
<!-- contract:courses 200 -->
```json
{
  "gradeYear": 1,
  "term": 2,
  "totalCredits": 32,
  "courses": [
    { "id": "11", "name": "공통국어2", "courseType": "COMMON", "credits": 4, "status": "IN_PROGRESS", "achievementRate": 78, "riskLevel": "NORMAL" },
    { "id": "12", "name": "공통수학2", "courseType": "COMMON", "credits": 4, "status": "IN_PROGRESS", "achievementRate": 46, "riskLevel": "CAUTION" },
    { "id": "13", "name": "공통영어2", "courseType": "COMMON", "credits": 4, "status": "IN_PROGRESS", "achievementRate": 72, "riskLevel": "NORMAL" },
    { "id": "14", "name": "한국사2", "courseType": "COMMON", "credits": 3, "status": "IN_PROGRESS", "achievementRate": 81, "riskLevel": "NORMAL" },
    { "id": "15", "name": "통합사회2", "courseType": "COMMON", "credits": 4, "status": "IN_PROGRESS", "achievementRate": 69, "riskLevel": "NORMAL" },
    { "id": "16", "name": "통합과학2", "courseType": "COMMON", "credits": 4, "status": "IN_PROGRESS", "achievementRate": 35, "riskLevel": "RISK", "requiredAverage": 45 },
    { "id": "17", "name": "과학탐구실험2", "courseType": "COMMON", "credits": 1, "status": "IN_PROGRESS", "achievementRate": 88, "riskLevel": "NORMAL" },
    { "id": "18", "name": "운동과 건강", "courseType": "GENERAL", "credits": 2, "status": "IN_PROGRESS", "achievementRate": 85, "riskLevel": "NORMAL" },
    { "id": "19", "name": "음악", "courseType": "GENERAL", "credits": 3, "status": "IN_PROGRESS", "achievementRate": 78.99999999999999, "riskLevel": "NORMAL" },
    { "id": "20", "name": "창의적 체험활동", "courseType": "CREATIVE", "credits": 3, "status": "IN_PROGRESS", "achievementRate": null, "riskLevel": "NORMAL" }
  ]
}
```

### 4.3 GET /required-courses
아직 이수하지 않은 공통과목: `courseType`이 `COMMON`이고 `status`가 `COMPLETED`가 아닌 과목(모든 학기). `remainingCount`는 `courses`의 개수.

응답 200
<!-- contract:required-courses 200 -->
```json
{
  "remainingCount": 7,
  "courses": [
    { "id": "11", "name": "공통국어2", "courseType": "COMMON", "credits": 4, "status": "IN_PROGRESS", "achievementRate": 78, "riskLevel": "NORMAL" },
    { "id": "12", "name": "공통수학2", "courseType": "COMMON", "credits": 4, "status": "IN_PROGRESS", "achievementRate": 46, "riskLevel": "CAUTION" },
    { "id": "13", "name": "공통영어2", "courseType": "COMMON", "credits": 4, "status": "IN_PROGRESS", "achievementRate": 72, "riskLevel": "NORMAL" },
    { "id": "14", "name": "한국사2", "courseType": "COMMON", "credits": 3, "status": "IN_PROGRESS", "achievementRate": 81, "riskLevel": "NORMAL" },
    { "id": "15", "name": "통합사회2", "courseType": "COMMON", "credits": 4, "status": "IN_PROGRESS", "achievementRate": 69, "riskLevel": "NORMAL" },
    { "id": "16", "name": "통합과학2", "courseType": "COMMON", "credits": 4, "status": "IN_PROGRESS", "achievementRate": 35, "riskLevel": "RISK", "requiredAverage": 45 },
    { "id": "17", "name": "과학탐구실험2", "courseType": "COMMON", "credits": 1, "status": "IN_PROGRESS", "achievementRate": 88, "riskLevel": "NORMAL" }
  ]
}
```

### 4.4 GET /catalog?query=공통국어
표준 과목 검색. 과목명 부분 일치이며 공백은 무시한다(`확률과통계`로 `확률과 통계`를 찾는다). 최대 10개, 목록 순서대로. `query`가 비어 있거나 없으면 빈 배열.

응답 200
<!-- contract:catalog 200 -->
```json
[
  { "id": "1", "name": "공통국어1", "subjectGroup": "국어", "courseType": "COMMON" },
  { "id": "2", "name": "공통국어2", "subjectGroup": "국어", "courseType": "COMMON" }
]
```

### 4.5 POST /courses
과목 등록. 응답은 만든 과목 하나(`CourseItem`). 평가가 없으므로 `achievementRate`는 `null`, `riskLevel`은 `NO_DATA`(창체는 `NORMAL`).

요청 본문
| 필드 | 필수 | 설명 |
|---|---|---|
| `gradeYear`, `term` | 예 | 학년 1~3, 학기 1~2 |
| `catalogId` | 예(값은 null 가능) | 목록 과목이면 표준 과목 ID. 목록에 없는 과목(직접 입력)이면 `null` |
| `customName` | 직접 입력일 때 | 과목명 |
| `courseType` | 직접 입력일 때 | 과목 유형. 목록 과목이면 보내도 무시하고 목록 값을 쓴다 |
| `credits` | 예 | 학점. 목록 과목도 요청 값을 쓴다(학교 편성에 맞춰 바꿀 수 있음) |
| `status` | 예 | `IN_PROGRESS` / `COMPLETED`. 미래 학기도 `COMPLETED` 가능 |
| `writtenWeight`, `performanceWeight` | 예 | 지필·수행 반영 비율. 창체는 보낸 값과 관계없이 0/0으로 저장 |
| `gradeDisplay` | 창체가 아니면 예 | 성적 표기 방식. 창체는 `null`로 저장 |

- 목록 과목: 과목명과 유형은 표준 과목 값을 쓴다.
- 서버가 저장하는 값: `catalogId`(직접 입력이면 null), 과목명은 목록 과목이면 표준 과목 이름, 직접 입력이면 앞뒤 공백을 뺀 `customName`. 결석 수 0, 총 수업 수 null.

검증 (실패하면 400, 필드별 문구)
| 필드 | 조건 | 문구 |
|---|---|---|
| `term` | 학년 1~3 정수, 학기 1 또는 2 | 학기를 선택하세요. |
| `name` | 목록 과목인데 `catalogId`가 목록에 없음 | 과목 목록에서 찾을 수 없는 과목입니다. |
| `name` | 직접 입력인데 과목명이 비어 있음(공백만 포함) | 과목명을 입력하세요. |
| `name` | 같은 학년·학기에 같은 과목명이 이미 있음(공백·대소문자 무시) | 같은 학기에 이미 등록된 과목입니다. |
| `courseType` | 직접 입력인데 유형이 없거나 5개 값이 아님 | 과목 유형을 선택하세요. |
| `credits` | 1 이상 정수 | 학점은 1 이상의 정수여야 합니다. |
| `writtenWeight` | 창체가 아니면 두 비율이 0~100 정수이고 합 100 | 지필과 수행 반영 비율의 합은 100%여야 합니다. |
| `status` | `IN_PROGRESS` 또는 `COMPLETED` | 이수 상태를 선택하세요. |
| `gradeDisplay` | 창체가 아니면 3개 값 중 하나 | 성적 표기 방식을 선택하세요. |

목록 과목 등록: 요청
<!-- contract-request:register-catalog -->
```json
{
  "gradeYear": 1,
  "term": 2,
  "catalogId": "17",
  "credits": 4,
  "status": "IN_PROGRESS",
  "writtenWeight": 60,
  "performanceWeight": 40,
  "gradeDisplay": "ACHIEVEMENT_AND_RANK"
}
```

응답 201
<!-- contract:register-catalog 201 -->
```json
{
  "id": "21",
  "name": "확률과 통계",
  "courseType": "GENERAL",
  "credits": 4,
  "status": "IN_PROGRESS",
  "achievementRate": null,
  "riskLevel": "NO_DATA"
}
```

목록에 없는 과목(직접 입력) 등록: 요청
<!-- contract-request:register-custom -->
```json
{
  "gradeYear": 2,
  "term": 1,
  "catalogId": null,
  "customName": "AI 기초",
  "courseType": "CAREER",
  "credits": 2,
  "status": "IN_PROGRESS",
  "writtenWeight": 0,
  "performanceWeight": 100,
  "gradeDisplay": "THREE_LEVEL"
}
```

응답 201
<!-- contract:register-custom 201 -->
```json
{
  "id": "22",
  "name": "AI 기초",
  "courseType": "CAREER",
  "credits": 2,
  "status": "IN_PROGRESS",
  "achievementRate": null,
  "riskLevel": "NO_DATA"
}
```

같은 학기에 이미 있는 과목(공통국어2) 등록: 요청
<!-- contract-request:register-duplicate -->
```json
{
  "gradeYear": 1,
  "term": 2,
  "catalogId": "2",
  "credits": 4,
  "status": "IN_PROGRESS",
  "writtenWeight": 60,
  "performanceWeight": 40,
  "gradeDisplay": "ACHIEVEMENT_AND_RANK"
}
```

응답 400
<!-- contract:register-duplicate 400 -->
```json
{
  "message": "입력값을 확인하세요.",
  "fieldErrors": { "name": "같은 학기에 이미 등록된 과목입니다." }
}
```

여러 필드가 틀린 경우: 요청
<!-- contract-request:register-invalid -->
```json
{
  "gradeYear": 1,
  "term": 2,
  "catalogId": null,
  "customName": "",
  "credits": 0,
  "status": "IN_PROGRESS",
  "writtenWeight": 60,
  "performanceWeight": 50,
  "gradeDisplay": "ACHIEVEMENT_AND_RANK"
}
```

응답 400
<!-- contract:register-invalid 400 -->
```json
{
  "message": "입력값을 확인하세요.",
  "fieldErrors": { "courseType": "과목 유형을 선택하세요.", "name": "과목명을 입력하세요.", "credits": "학점은 1 이상의 정수여야 합니다.", "writtenWeight": "지필과 수행 반영 비율의 합은 100%여야 합니다." }
}
```

### 4.6 GET /courses/{courseId}
과목 상세와 평가 목록. 점수 입력 패널이 쓴다. 없는 과목은 404.

응답 200 (통합과학2)
<!-- contract:course-detail 200 -->
```json
{
  "id": "16",
  "name": "통합과학2",
  "courseType": "COMMON",
  "credits": 4,
  "status": "IN_PROGRESS",
  "achievementRate": 35,
  "riskLevel": "RISK",
  "requiredAverage": 45,
  "gradeYear": 1,
  "term": 2,
  "writtenWeight": 60,
  "performanceWeight": 40,
  "assessments": [
    { "id": "37", "kind": "WRITTEN", "title": "중간고사", "weightPercent": 30, "maxScore": 100, "score": 25, "evaluatedOn": "2026-10-20", "taskId": null },
    { "id": "38", "kind": "PERFORMANCE", "title": "실험 보고서", "weightPercent": 20, "maxScore": 100, "score": 50, "evaluatedOn": "2026-10-06", "taskId": null }
  ]
}
```

없는 과목: 응답 404
<!-- contract:course-detail-not-found 404 -->
```json
{
  "message": "과목을 찾을 수 없습니다.",
  "fieldErrors": {}
}
```

### 4.7 PATCH /courses/{courseId}
이수 상태 변경. 본문은 `{ "status": ... }` 하나. 응답은 바뀐 과목 하나(`CourseItem`). 이수 위험·주의 과목도 제한 없이 바꿀 수 있다. 없는 과목은 404.
- 응답의 `riskLevel`, `requiredAverage`는 이수 상태와 관계없이 계산한 값이다(아래 예시처럼 이수 완료여도 `RISK`가 올 수 있음). 화면은 이수 완료 과목에 위험·주의 표시와 필요 평균 안내를 보여 주지 않는다.

| 필드 | 조건 | 문구 |
|---|---|---|
| `status` | `IN_PROGRESS` 또는 `COMPLETED` | 이수 상태를 선택하세요. |

요청 (통합과학2를 이수 완료로)
<!-- contract-request:change-status -->
```json
{
  "status": "COMPLETED"
}
```

응답 200
<!-- contract:change-status 200 -->
```json
{
  "id": "16",
  "name": "통합과학2",
  "courseType": "COMMON",
  "credits": 4,
  "status": "COMPLETED",
  "achievementRate": 35,
  "riskLevel": "RISK",
  "requiredAverage": 45
}
```

잘못된 상태 값: 요청
<!-- contract-request:change-status-invalid -->
```json
{
  "status": "DONE"
}
```

응답 400
<!-- contract:change-status-invalid 400 -->
```json
{
  "message": "입력값을 확인하세요.",
  "fieldErrors": { "status": "이수 상태를 선택하세요." }
}
```

(문서의 다음 예시들은 통합과학2를 다시 `IN_PROGRESS`로 되돌린 상태에서 호출한 것이다.)
<!-- contract:change-status-back 200 -->

### 4.8 DELETE /courses/{courseId}
과목 삭제. 그 과목의 평가도 함께 삭제한다. 성공하면 204, 본문 없음. 없는 과목(이미 삭제한 과목 포함)은 404.

`DELETE /courses/22` (4.5에서 등록한 AI 기초): 응답 204, 본문 없음
<!-- contract:delete-course 204 -->

같은 과목을 다시 삭제: 응답 404
<!-- contract:delete-course-not-found 404 -->
```json
{
  "message": "과목을 찾을 수 없습니다.",
  "fieldErrors": {}
}
```

### 4.9 POST /courses/{courseId}/assessments
평가 추가. 응답은 만든 평가 하나(`Assessment`, `taskId`는 `null`). 없는 과목은 404.

요청 본문: `kind`, `title`, `weightPercent`, `maxScore`, `score`(미입력이면 `null`), `evaluatedOn`. 저장할 때 `title`의 앞뒤 공백을 뺀다.

검증 (4.10 수정도 같음)
| 필드 | 조건 | 문구 |
|---|---|---|
| `title` | 공백만 있으면 안 됨 | 평가 이름을 입력하세요. |
| `evaluatedOn` | `YYYY-MM-DD` 형식 | 날짜를 입력하세요. |
| `maxScore` | 0보다 큼 | 만점은 0보다 커야 합니다. |
| `score` | `null`이 아니면 0 이상 | 득점은 0 이상이어야 합니다. |
| `score` | `null`이 아니면 만점 이하 | 득점은 만점(`{만점}`점) 이하여야 합니다. |
| `weightPercent` | 0보다 큼 | 반영 비율은 0보다 커야 합니다. |
| `weightPercent` | 같은 종류 평가의 반영 비율 합(수정이면 자기 자신 제외) + 이 값 ≤ 과목의 그 종류 반영 비율(`writtenWeight` 또는 `performanceWeight`) | `{지필\|수행}` 반영 비율 합이 `{한도}`%를 넘습니다. (이미 `{사용}`% 사용, 남은 `{남은}`%) |

통합과학2에 수행평가 추가: 요청
<!-- contract-request:add-assessment -->
```json
{
  "kind": "PERFORMANCE",
  "title": "수행평가 2",
  "weightPercent": 20,
  "maxScore": 100,
  "score": 80,
  "evaluatedOn": "2026-10-28"
}
```

응답 201
<!-- contract:add-assessment 201 -->
```json
{
  "id": "45",
  "kind": "PERFORMANCE",
  "title": "수행평가 2",
  "weightPercent": 20,
  "maxScore": 100,
  "score": 80,
  "evaluatedOn": "2026-10-28",
  "taskId": null
}
```

추가 후 과목 상세(성취율 47.857…% → 주의, 이수 위험이 아니라 `requiredAverage` 없음): 응답 200
<!-- contract:course-detail-after-add 200 -->
```json
{
  "id": "16",
  "name": "통합과학2",
  "courseType": "COMMON",
  "credits": 4,
  "status": "IN_PROGRESS",
  "achievementRate": 47.85714285714286,
  "riskLevel": "CAUTION",
  "gradeYear": 1,
  "term": 2,
  "writtenWeight": 60,
  "performanceWeight": 40,
  "assessments": [
    { "id": "37", "kind": "WRITTEN", "title": "중간고사", "weightPercent": 30, "maxScore": 100, "score": 25, "evaluatedOn": "2026-10-20", "taskId": null },
    { "id": "38", "kind": "PERFORMANCE", "title": "실험 보고서", "weightPercent": 20, "maxScore": 100, "score": 50, "evaluatedOn": "2026-10-06", "taskId": null },
    { "id": "45", "kind": "PERFORMANCE", "title": "수행평가 2", "weightPercent": 20, "maxScore": 100, "score": 80, "evaluatedOn": "2026-10-28", "taskId": null }
  ]
}
```

득점이 만점보다 큼: 요청
<!-- contract-request:add-assessment-invalid-score -->
```json
{
  "kind": "WRITTEN",
  "title": "기말고사",
  "weightPercent": 30,
  "maxScore": 100,
  "score": 120,
  "evaluatedOn": "2026-12-16"
}
```

응답 400
<!-- contract:add-assessment-invalid-score 400 -->
```json
{
  "message": "입력값을 확인하세요.",
  "fieldErrors": { "score": "득점은 만점(100점) 이하여야 합니다." }
}
```

수행 반영 비율 초과(통합과학2 수행 40% 중 이미 40% 사용): 요청
<!-- contract-request:add-assessment-invalid-weight -->
```json
{
  "kind": "PERFORMANCE",
  "title": "수행평가 3",
  "weightPercent": 10,
  "maxScore": 100,
  "score": null,
  "evaluatedOn": "2026-11-20"
}
```

응답 400
<!-- contract:add-assessment-invalid-weight 400 -->
```json
{
  "message": "입력값을 확인하세요.",
  "fieldErrors": { "weightPercent": "수행 반영 비율 합이 40%를 넘습니다. (이미 40% 사용, 남은 0%)" }
}
```

### 4.10 PUT /courses/{courseId}/assessments/{assessmentId}
평가 수정. 본문과 검증은 4.9와 같다. 응답은 수정한 평가 하나(`Assessment`). 없는 과목이면 404 "과목을 찾을 수 없습니다.", 그 과목의 평가가 아니면 404 "평가를 찾을 수 없습니다.".

`PUT /courses/16/assessments/45`: 요청
<!-- contract-request:update-assessment -->
```json
{
  "kind": "PERFORMANCE",
  "title": "수행평가 2",
  "weightPercent": 20,
  "maxScore": 100,
  "score": 60,
  "evaluatedOn": "2026-10-28"
}
```

응답 200
<!-- contract:update-assessment 200 -->
```json
{
  "id": "45",
  "kind": "PERFORMANCE",
  "title": "수행평가 2",
  "weightPercent": 20,
  "maxScore": 100,
  "score": 60,
  "evaluatedOn": "2026-10-28",
  "taskId": null
}
```

다른 과목(13, 공통영어2) 경로로 같은 평가 수정 `PUT /courses/13/assessments/45`: 요청
<!-- contract-request:update-assessment-not-found -->
```json
{
  "kind": "PERFORMANCE",
  "title": "수행평가 2",
  "weightPercent": 20,
  "maxScore": 100,
  "score": 60,
  "evaluatedOn": "2026-10-28"
}
```

응답 404
<!-- contract:update-assessment-not-found 404 -->
```json
{
  "message": "평가를 찾을 수 없습니다.",
  "fieldErrors": {}
}
```

### 4.11 DELETE /courses/{courseId}/assessments/{assessmentId}
평가 삭제. 성공하면 204, 본문 없음. 없는 과목, 또는 그 과목의 평가가 아니면 404.

`DELETE /courses/16/assessments/45`: 응답 204, 본문 없음
<!-- contract:delete-assessment 204 -->

## 5. 계산 규칙 (서버가 구현)

성취율, 출석률, 위험 단계, 필요 평균은 **DB에 저장하지 않고 응답할 때마다 계산한다**. 기준값은 설정값(credit_completion_rule, credit_graduation_rule)에서 읽는다.

| 설정 | 값 | 프론트 구현 위치 |
|---|---|---|
| 최소 출석률 | 66.67% (모든 유형) | `COMPLETION_RULES.minAttendanceRate` |
| 최소 성취율 | 공통 40% (그 밖 유형은 없음) | `COMPLETION_RULES.minAchievementRate` |
| 주의 상한 | 50% (최소 성취율 이상 이 값 미만이면 주의) | `COMPLETION_RULES.cautionBelowRate` |
| 졸업 학점 | 192 (교과 174 + 창체 18) | `GRADUATION_RULES` |

- **성취율(%)** = Σ(득점 ÷ 만점 × 반영비율) ÷ Σ(득점이 있는 평가의 반영비율) × 100. 득점이 `null`인 평가는 분자·분모에서 모두 뺀다. 득점이 있는 평가가 없으면 `null`. 창체는 항상 `null`.
- **출석률(%)** = (총 수업 수 − 결석 수) ÷ 총 수업 수 × 100. 총 수업 수가 없으면(null 또는 0 이하) 100%로 본다.
- **위험 단계** (위에서부터 처음 맞는 것. 성취율은 반올림하기 전 값으로 판정):
  1. 출석률 < 최소 출석률 → `RISK` (모든 유형)
  2. 창체 → `NORMAL`
  3. 성취율 `null` → `NO_DATA`
  4. 최소 성취율이 없는 유형(일반선택·진로선택·융합선택) → `NORMAL`
  5. 성취율 < 40 → `RISK`
  6. 성취율 < 50 → `CAUTION`
  7. 그 밖 → `NORMAL`
- **필요 평균(%)** = (최소 성취율 × 100 − 성취율 × 득점이 있는 평가의 반영비율 합) ÷ (100 − 득점이 있는 평가의 반영비율 합).
  - `riskLevel`이 `RISK`이고, 최소 성취율이 있는 유형(공통)이며, 성취율이 최소 성취율(40) 미만일 때만 계산해 `requiredAverage`로 넣는다. 출석률 미달로 `RISK`여도 성취율이 40 이상이면 넣지 않는다.
  - 남은 반영비율(100 − 득점이 있는 평가의 반영비율 합)이 0 이하면 넣지 않는다.
  - 100을 넘어도 그대로 넣는다(화면이 "남은 평가로는 기준 도달이 어렵습니다"로 표시).
  - 예: 득점이 있는 평가의 반영비율 합 50, 성취율 35 → (4000 − 1750) ÷ 50 = 45.
- **이수 상태와의 관계**: API는 이수 상태와 관계없이 `riskLevel`, `requiredAverage`를 계산해 돌려준다. 화면은 위험·주의 표시와 필요 평균 안내를 **수강 중인 과목에만** 보여 주고, 경고 배너(`summary.alert`)도 **수강 중인 과목만** 센다.
- 화면 표시: 성취율은 정수로 반올림, 필요 평균은 올림(“평균 N점 이상”).

구현 참고 파일(프론트, 같은 규칙을 단위 테스트로 확인함)
- frontend/src/modules/credit/domain/rules.ts: 설정값
- frontend/src/modules/credit/domain/completion.ts: 성취율, 출석률, 위험 단계, 필요 평균 (테스트 completion.test.ts, PRD 6장 테스트 케이스 7개 포함)
- frontend/src/modules/credit/domain/validation.ts: 평가 입력 검증
- frontend/src/modules/credit/domain/courseRegistration.ts: 과목 등록 검증
- frontend/src/mocks/credit.ts: 각 API의 응답 조립(요약 합계, 필수 과목 조건, 404 처리 등)

## 6. DB와의 대응 (PRD 7장)

모든 테이블은 `credit_` 접두사, PK는 BIGINT(응답에서는 문자열). 계산 값은 저장하지 않는다.

학생 구분: `credit_student_course.student_id`(문자열)로 학생을 나눈다. 평가는 과목 FK(`student_course_id`)를 따라 학생이 정해지고, 표준 과목 목록과 기준 테이블은 학생과 무관하다. 지금은 로그인이 없어 모든 API가 데모 학생 1명(고정 `student_id`)의 데이터만 읽고 쓴다. 로그인 도입 후 다른 학생의 과목·평가 ID 요청을 어떻게 처리할지는 정하지 않았다(PROGRESS.md "미정").

### 과목 (`CourseItem`, `CourseDetail`) ← credit_student_course
| 응답 필드 | 출처 |
|---|---|
| `id` | `credit_student_course.id` |
| `name` | `catalog_id`가 있으면 `credit_course_catalog.name`, 없으면 `custom_name` |
| `courseType` | `credit_student_course.course_type` (목록 과목도 등록할 때 목록 값을 복사해 저장) |
| `credits` | `credit_student_course.credits` |
| `status` | `credit_student_course.status` |
| `gradeYear`, `term` | `grade_year`, `term` |
| `writtenWeight`, `performanceWeight` | `written_weight`, `performance_weight` |
| `achievementRate` | 계산 (그 과목의 credit_assessment) |
| `riskLevel` | 계산 (성취율 + 출석률(`absent_count`, `total_sessions`) + credit_completion_rule) |
| `requiredAverage` | 계산 |
| `assessments` | `credit_assessment` (`student_course_id` = 과목 ID) |
| (응답에 없음) | `student_id`, `catalog_id`, `grade_display`, `absent_count`, `total_sessions`는 저장만 하고 지금 응답에는 내보내지 않는다 |

### 평가 (`Assessment`) ← credit_assessment
| 응답 필드 | 출처 |
|---|---|
| `id` | `id` |
| `kind` | `kind` |
| `title` | `title` |
| `weightPercent` | `weight_percent` |
| `maxScore` | `max_score` |
| `score` | `score` (NULL이면 미입력) |
| `evaluatedOn` | `evaluated_on` |
| `taskId` | `task_id` (이번 단계는 항상 NULL) |

### 표준 과목 (`CatalogItem`) ← credit_course_catalog
| 응답 필드 | 출처 |
|---|---|
| `id` | `id` |
| `name` | `name` |
| `subjectGroup` | `subject_group` |
| `courseType` | `course_type` |

### 요약 (`/summary`)
| 응답 필드 | 출처 |
|---|---|
| `graduationCredits`, `subjectCredits.required`, `creativeCredits.required` | `credit_graduation_rule.total_credits`, `subject_credits`, `creative_credits` |
| `completedCredits`, `inProgressCredits`, `subjectCredits.earned`, `creativeCredits.earned` | 계산 (그 학생의 `credit_student_course`를 `status`, `course_type`별로 `credits` 합) |
| `remainingCredits` | 계산 |
| `alert` | 계산 (수강 중 과목의 위험 단계) |

### 설정 테이블
| 테이블 | 쓰는 곳 |
|---|---|
| `credit_completion_rule` (`course_type`, `effective_year`, `min_attendance`, `min_achievement`) | 최소 출석률, 공통 최소 성취율 |
| `credit_graduation_rule` (`effective_year`, `total_credits`, `subject_credits`, `creative_credits`) | 졸업 학점 |

## 7. 학생부 관리 공통: 희망 학과 (`/api/student/goal`)

학생부 관리의 모든 탭(학점 현황, 수행평가, 생기부 관리, 성적 관리)이 같은 값을 쓰는 학생의 희망 학과와 목표 대학이다. 학생당 1개이고, 지금은 데모 학생 고정이다.
- 학점 모듈 API가 아니라서 경로 접두사가 `/api/student/credit`가 아니라 **`/api/student/goal`**이다. JSON·ID·오류 형식은 1장과 같다.
- 이 장의 예시는 실제 백엔드(로컬)를 호출해 받은 응답이다. contract.test.ts 비교 대상이 아니라서 `<!-- contract:… -->` 표시를 붙이지 않는다.
- DB: `student_goal` (V8). `student_id`(VARCHAR(100), 유니크), `department_id`(→ `credit_department.id`), `target_university`(VARCHAR(100), NULL 허용), `updated_at`.

### 7.1 GET /api/student/goal
저장된 희망 학과와 목표 대학. 저장된 값이 없으면 **200에 본문이 JSON `null`**이다(빈 본문이 아님).

응답 200 (저장된 값 없음)
```json
null
```

응답 200 (저장됨)
```json
{
  "department": { "id": "36", "name": "간호학과", "field": "보건·의약학" },
  "targetUniversity": "서울대학교"
}
```

| 필드 | 타입 | 설명 |
|---|---|---|
| `department.id` | string | 학과 ID (`credit_department.id`) |
| `department.name` | string | 학과명 |
| `department.field` | string \| null | 계열 (예: 보건·의약학) |
| `targetUniversity` | string \| null | 목표 대학. 입력하지 않았으면 `null` |

### 7.2 PUT /api/student/goal
저장 또는 변경(없으면 만들고, 있으면 바꾼다). 응답은 저장된 값(7.1과 같은 모양), 200.

요청
```json
{ "departmentId": "36", "targetUniversity": "서울대학교" }
```

| 필드 | 필수 | 설명 |
|---|---|---|
| `departmentId` | 예 | 학과 ID |
| `targetUniversity` | 아니오 | 앞뒤 공백을 빼고 저장한다. 없거나 비어 있으면 `null`로 저장(기존 값도 지워짐) |

검증과 실패 응답
| 조건 | 응답 |
|---|---|
| `departmentId`가 없거나 비어 있음 | 400 `{ "message": "입력값을 확인하세요.", "fieldErrors": { "departmentId": "희망 학과를 선택하세요." } }` |
| `targetUniversity`가 100자를 넘음 | 400 `fieldErrors.targetUniversity`: "목표 대학은 100자 이하로 입력하세요." |
| 없는 학과 ID(숫자가 아닌 값 포함) | 404 `{ "message": "학과를 찾을 수 없습니다.", "fieldErrors": {} }` |

- 프론트: `frontend/src/goal/`(api.ts, GoalProvider)에서 한 번 불러와 컨텍스트로 모든 탭에 제공한다. 학과 검색은 기존 `GET /api/student/credit/departments?query=`를 그대로 쓴다.

## 8. 생기부 관리: 세특 초안 (`/api/student/record/drafts`)

과목별 세특(세부능력 및 특기사항) 초안을 학기별로 정리하고 작성·제출한다. 데모 학생 고정. 선생님 확인(코멘트, 수정 요청, 확인 완료)과 AI는 아직 없다.
- 경로 접두사는 `/api/student/record`. JSON·ID·오류 형식은 1장과 같다. 일시(`submittedAt`, `createdAt`, `updatedAt`)는 `YYYY-MM-DDTHH:mm:ss`.
- 이 장의 예시는 실제 백엔드(로컬)를 호출해 받은 응답이다. contract.test.ts 비교 대상이 아니라서 `<!-- contract:… -->` 표시를 붙이지 않는다.
- DB: `record_draft` (V9). (`student_id`, `semester`, `subject_name`)은 하나만 있다. `course_id`는 `credit_student_course.id`(과목을 지우면 NULL).

값
| 필드 | 값 |
|---|---|
| `semester` | `'1-1'`, `'1-2'`, `'2-1'`, `'2-2'`, `'3-1'`, `'3-2'` (학년-학기) |
| `source` | `NEW`(이번에 작성하는 초안), `PAST`(이미 확정된 과거 기록을 옮겨 적은 것) |
| `status` | `DRAFT`(작성 중), `SUBMITTED`(제출), `REVISION_REQUESTED`(수정 요청), `CONFIRMED`(확인 완료). 과거 기록은 항상 `CONFIRMED`. 목록 카드에서만 `NONE`(초안 없음) |

학생이 고칠 수 있는 상태(저장·제출)는 `DRAFT`, `REVISION_REQUESTED`뿐이다. 그 밖에는 400 "제출했거나 확인이 끝난 세특은 수정할 수 없습니다." 이 프로그램은 참고용이라 제출(`SUBMITTED`)한 뒤에도 학생이 "제출 취소"(8.6)로 `DRAFT`에 되돌려 다시 고칠 수 있다. `CONFIRMED`(과거 기록 포함)는 계속 고칠 수도 취소할 수도 없다.

상태 전이 (학생 쪽. 선생님 쪽 전이는 아직 API가 없다)
| 지금 상태 | 동작 | 다음 상태 |
|---|---|---|
| (없음) | POST `/drafts` `source: NEW` | `DRAFT` |
| (없음) | POST `/drafts` `source: PAST` | `CONFIRMED` |
| `DRAFT`, `REVISION_REQUESTED` | PUT `/drafts/{id}` | 그대로 |
| `DRAFT`, `REVISION_REQUESTED` | POST `/drafts/{id}/submit` | `SUBMITTED` |
| `SUBMITTED` | POST `/drafts/{id}/withdraw` | `DRAFT` (`submittedAt` 지움) |
| `SUBMITTED` | (선생님, 예정) 수정 요청 / 확인 | `REVISION_REQUESTED` / `CONFIRMED` |
| `CONFIRMED` | 없음 (저장·제출·제출 취소 모두 400) | — |

### 8.1 GET /api/student/record/drafts?semester=1-2
학기별 세특 카드. 그 학기에 등록한 과목(창체 제외)을 등록 순서로 먼저 두고, 초안이 없으면 `status: "NONE"` 카드(`id`·`source`·`updatedAt`은 null)로 보여 준다. 초안은 `courseId`로, 연결이 끊긴 초안은 과목명(공백·대소문자 무시)으로 등록 과목에 붙인다. 등록 과목에 붙지 않은 초안(과거 기록 등)은 그 뒤에 만든 순서로 둔다.
- `semester`가 없거나 틀리면 400 `fieldErrors.semester`: "학기를 선택하세요."

응답 200 (초안이 하나도 없을 때, 앞 2개만)
```json
{
  "semester": "1-2",
  "items": [
    { "id": null, "semester": "1-2", "subjectName": "공통국어2", "courseId": "11", "source": null, "status": "NONE", "updatedAt": null },
    { "id": null, "semester": "1-2", "subjectName": "공통수학2", "courseId": "12", "source": null, "status": "NONE", "updatedAt": null }
  ]
}
```

### 8.2 GET /api/student/record/drafts/{id}
세특 상세. 없으면 404 "세특을 찾을 수 없습니다."

응답 200
| 필드 | 타입 | 설명 |
|---|---|---|
| `id`, `semester`, `subjectName`, `courseId`, `source`, `status` | | 위 표와 같음. `courseId`는 null 가능 |
| `motive`, `process`, `result`, `careerLink` | string | 4칸(탐구 동기, 활동 과정, 결과와 배운 점, 진로 연결). 비어 있으면 `""` |
| `guidelineTitle`, `guidelineDetail` | string \| null | 가이드라인(지금 화면에서는 쓰지 않음) |
| `teacherComment` | string \| null | 선생님 코멘트 |
| `submittedAt` | string \| null | 마지막 제출 일시 |
| `createdAt`, `updatedAt` | string | 만든·고친 일시 |

### 8.3 POST /api/student/record/drafts
새 초안 또는 과거 기록 만들기. 응답 201, 8.2 상세.

요청
| 필드 | 필수 | 설명 |
|---|---|---|
| `semester` | 예 | 학년-학기 |
| `source` | 예 | `NEW` 또는 `PAST` |
| `courseId` | 아니오 | `NEW`일 때 등록 과목 ID. 있으면 과목명은 그 과목 이름을 쓴다. `PAST`면 무시 |
| `subjectName` | `courseId`가 없으면 예 | 과목명(앞뒤 공백 제거, 100자 이하) |
| `motive`, `process`, `result`, `careerLink` | 아니오 | 없으면 `""` |
| `guidelineTitle`, `guidelineDetail` | 아니오 | 공백이면 null |

- `NEW` → `DRAFT`, `PAST` → `CONFIRMED`로 저장.

검증과 실패 응답
| 조건 | 응답 |
|---|---|
| 학기가 없거나 틀림 | 400 `fieldErrors.semester`: "학기를 선택하세요." |
| `source`가 NEW·PAST가 아님 | 400 `fieldErrors.source`: "기록 종류(NEW 또는 PAST)를 선택하세요." |
| 과목명이 비어 있음 / 100자 초과 | 400 `fieldErrors.subjectName`: "과목명을 입력하세요." / "과목명은 100자 이하로 입력하세요." |
| 같은 학기에 같은 과목명이 이미 있음 | 400 `fieldErrors.subjectName`: "이 학기에 같은 과목의 세특이 이미 있습니다." |
| `courseId`가 다른 학기의 과목 | 400 `fieldErrors.courseId`: "선택한 학기에 등록한 과목이 아닙니다." |
| `courseId`가 없는 과목 | 404 "과목을 찾을 수 없습니다." |
| `PAST`인데 4칸이 모두 비어 있음(공백만 포함) | 400 "과거 기록은 내용을 한 칸 이상 입력하세요." (fieldErrors 빈 객체) |

요청 예시 (과거 기록)
```json
{ "semester": "1-1", "subjectName": "독서", "source": "PAST", "motive": "과학 고전을 읽고 실험 설계에 관심이 생김", "process": "", "result": "", "careerLink": "" }
```

### 8.4 PUT /api/student/record/drafts/{id}
4칸과 가이드라인 저장(보낸 값으로 통째로 바꿈, 없는 칸은 `""`). 응답 200, 8.2 상세. `DRAFT`, `REVISION_REQUESTED`가 아니면 400 "제출했거나 확인이 끝난 세특은 수정할 수 없습니다.", 없으면 404.

요청
```json
{ "motive": "실험 결과가 교과서와 달라서 이유가 궁금했다", "process": "변인을 바꿔 세 번 반복 측정했다", "result": "", "careerLink": "소프트웨어학과" }
```

### 8.5 POST /api/student/record/drafts/{id}/submit
제출(`SUBMITTED`, `submittedAt` 기록). 본문 없음. 응답 200, 8.2 상세.
- 4칸이 모두 비어 있으면(공백만 포함) 400 "내용을 한 칸 이상 입력한 뒤 제출하세요." (fieldErrors 빈 객체)
- `DRAFT`, `REVISION_REQUESTED`가 아니면 400 "제출했거나 확인이 끝난 세특은 수정할 수 없습니다.", 없으면 404
- 선생님 코멘트는 제출해도 지우지 않는다.

### 8.6 POST /api/student/record/drafts/{id}/withdraw
제출 취소. `SUBMITTED`일 때만 `DRAFT`로 되돌리고 `submittedAt`을 `null`로 지운다. 본문 없음. 응답 200, 8.2 상세(4칸 내용과 선생님 코멘트는 그대로).
- `SUBMITTED`가 아니면(`DRAFT`, `REVISION_REQUESTED`, `CONFIRMED`, 과거 기록 포함) 400 `{ "message": "제출한 세특만 제출을 취소할 수 있습니다.", "fieldErrors": {} }`
- 없으면 404 "세특을 찾을 수 없습니다."
- 화면: 제출 상태의 읽기 전용 화면에 "제출 취소" 버튼. 브라우저 확인 창 대신 "제출을 취소할까요? [제출 취소] [닫기]" 2단계로 확인한다.

### 8.7 세특 방향 추천 (공통)
AI가 완성된 세특 문장을 쓰지 않고 **방향만** 3안 제안한다. 학생이 4칸은 직접 쓴다.
- 입력(서버가 모음): 희망 학과(이름·계열)와 목표 대학(7장), 과목명, 희망 학과 로드맵(`credit_department_subject`)에서 이 과목의 지정 — `CORE`(핵심) / `RECOMMENDED`(권장) / `UNSPECIFIED`(구분없음), 지정 대학 수. 과목은 등록 과목의 표준 과목 ID로, 없으면 과목명(공백·대소문자 무시)으로 찾는다.
- AI: Claude API(Java SDK). 프롬프트에 "완성된 세특 문장을 절대 쓰지 마라"를 명시하고, 응답은 JSON 스키마(구조화 출력)로 받아 파싱한다. API 키는 환경변수 `ANTHROPIC_API_KEY`로만 읽는다. 모델·제한 시간·최대 토큰은 설정값(`record.guideline.ai.*`, 환경변수 `RECORD_AI_MODEL`, `RECORD_AI_TIMEOUT_SECONDS`, `RECORD_AI_MAX_TOKENS`).
- **항상 3안을 돌려준다.** 키가 없거나 호출·파싱이 실패하거나 응답 모양이 틀리면(3안 미만, 예시·포인트가 2개 미만, 빈 제목·이유) 로드맵 데이터로 만든 고정 안내 3안으로 대체한다. 4안 이상이면 앞 3안, 예시·포인트가 4개 이상이면 앞 3개만 쓴다.

응답 200 (두 추천 API 공통)
| 필드 | 타입 | 설명 |
|---|---|---|
| `generatedBy` | `"AI"` \| `"FALLBACK"` | AI가 만든 안인지, 고정 안내인지(확인·로그용. 화면에는 표시하지 않는다) |
| `suggestions` | array(3) | 각 `{ title, reason, examples: string[2~3], points: string[2~3], basis: string[0~3] }` — 제목, 이유, 탐구·활동 예시, 4칸에 적을 때의 포인트, 왜 이 방향인지 근거 |

`basis`(왜 이 방향인지) 규칙
- 서버가 실제 데이터로 규칙에 따라 만든다(AI 응답이 아니다). AI 성공·실패(키 없음 포함)와 관계없이 같은 내용이고, 3안 모두 같은 줄을 받는다.
- 줄 순서: ① 희망 학과와 로드맵 지정(핵심·권장·구분없음, 조사 대학 수) 또는 "로드맵에 없는 과목" ② 현재 성취율(등록 과목에 입력된 평가가 있을 때, 반올림 %) ③ 이수 위험·주의 단계일 때 개념 보강 안내. 데이터가 없는 줄은 빠진다.
- 희망 학과가 없고 연결된 등록 과목도 없으면 빈 배열이다. 화면은 이때 `reason`만 보여 준다.
- `reason`에는 로드맵 지정 여부·지정 대학 수를 쓰지 않는다(근거와 반복하지 않게). 고정 안내와 AI 프롬프트 모두 같은 규칙.
- 학과 연결 강도: 희망 학과 로드맵의 핵심·권장 과목이면 학과 전공과의 연결을 강하게(2안 "○○ 내용을 △△ 전공 문제에 적용해 보기"), 로드맵에 없거나 구분없음인 과목이면 과목 자체에서 키운 역량을 앞세우고 학과 연결은 겹치는 관심사만 가볍게(2안 "○○에서 키운 역량을 구체적으로 남기기").
- 화면 이름은 "로드맵·성적 기반 안내". 채택하면 `guidelineDetail`(8.10)에 이유 다음 줄로 함께 저장된다.
- 성취율·이수 위험은 학점 현황과 같은 계산(서비스에서 계산, 저장하지 않음)을 쓴다. AI를 쓸 때는 같은 성취율·이수 상태를 프롬프트에도 넣는다.

응답 예시 (키가 없을 때의 고정 안내 규칙으로 만든 모양, 희망 학과 소프트웨어학과, 과목 확률과 통계(핵심), 1안만)
```json
{
  "generatedBy": "FALLBACK",
  "suggestions": [
    {
      "title": "확률과 통계 핵심 개념 하나를 깊게 파고들기",
      "reason": "소프트웨어학과 공부의 바탕이 되는 과목이라, 가장 궁금했던 개념 하나를 교과서 밖까지 확장하면 전공 기초 역량이 분명하게 드러나요.",
      "examples": ["수업 개념 하나를 골라 관련 책·자료로 넓혀 보기", "그 개념이 실제로 쓰이는 사례 찾아 정리하기"],
      "points": ["탐구 동기: 그 개념이 왜 궁금했는지 수업 장면을 떠올려 보기", "활동 과정: 어떤 자료를 어떤 순서로 찾았는지 기록해 두기"],
      "basis": ["희망 학과 소프트웨어학과의 핵심 과목이에요(조사 대학 6곳 중 5곳 지정)."]
    }
  ]
}
```

### 8.8 POST /api/student/record/drafts/{id}/guidelines
이미 있는 초안의 과목으로 방향 추천. 본문 없음. 응답 200(8.7). 초안이 없으면 404. 상태와 관계없이 추천은 받을 수 있다(화면은 고칠 수 있는 상태에서만 버튼을 보여 준다).

### 8.9 POST /api/student/record/guidelines
초안이 아직 없는 카드(DB에 행이 없음)에서 방향 추천. **DB에 아무것도 만들지 않는다.** 응답 200(8.7).
- 요청: `{ "semester": "1-2", "courseId": "16" }` 또는 `{ "semester": "2-1", "subjectName": "확률과 통계" }`. `courseId`가 있으면 과목명은 그 등록 과목 이름.
- 학기가 틀리면 400 `fieldErrors.semester`, 과목명이 없으면 400 `fieldErrors.subjectName`, 없는 `courseId`는 404 "과목을 찾을 수 없습니다."
- 이 카드에서 방향을 채택하면 그때 초안을 만든다: POST `/drafts`(8.3)에 지금 4칸과 `guidelineTitle`, `guidelineDetail`을 함께 보낸다.

### 8.10 PUT /api/student/record/drafts/{id}/guideline
채택한 방향을 `guideline_title`, `guideline_detail`에 저장한다. **4칸은 바꾸지 않는다.** 응답 200, 8.2 상세.
- 요청: `{ "title": "...", "detail": "..." }`. `title`은 앞뒤 공백 제거, 필수(빈 값이면 400 `fieldErrors.title`: "채택할 방향의 제목이 없습니다."), 200자 이하. `detail`은 비면 null.
- `DRAFT`, `REVISION_REQUESTED`가 아니면 400 "제출했거나 확인이 끝난 세특은 수정할 수 없습니다.", 없으면 404.
- 화면은 `detail`에 이유·탐구·활동 예시·4칸 포인트를 줄글로 저장하고, 4칸 위 접을 수 있는 "채택한 방향" 참고 영역에 보여 준다. 이후 PUT `/drafts/{id}`(8.4)로 4칸을 저장할 때도 지금 가이드라인을 함께 보내 유지한다.

### 8.11 GET /api/student/record/progress?semester=1-2
학기별 세특 진행 현황판(화면의 학기별 과목 목록을 겸한다). 새 테이블 없이 기존 데이터(세특 목록, 채택한 방향, 고른 활동, 저장된 "활동 과정", 제출 상태, 희망 학과 로드맵)로 계산한다. 학기가 틀리면 400 `fieldErrors.semester`(8.1과 같다).

응답 200
| 필드 | 타입 | 설명 |
|---|---|---|
| `semester` | string | 요청한 학기 |
| `stages` | array(3) | `{ key, label }`. 순서 `DIRECTION` 방향 선택 → `ACTIVITY_RECORD` 활동 기록 → `SUBMIT` 제출 |
| `items` | array | 과목별 행. 순서는 8.1 목록과 같다 |
| `items[].card` | object | 8.1 목록의 카드와 같은 모양(누르면 기존 상세를 연다. `updatedAt`이 최근 수정일, 초안이 없으면 `status: NONE`) |
| `items[].roadmapDesignation` | `"CORE"` \| `"RECOMMENDED"` \| null | 희망 학과 로드맵의 핵심·권장 과목이면 그 값. 희망 학과가 없거나 그 밖이면 null |
| `items[].directionSelected` | boolean | 채택한 방향(`guidelineTitle`)이 있는지 |
| `items[].activityCount` | number | 고른 활동 수(8.12) |
| `items[].stages` | array(3) | `{ key, state }`. `state`: `DONE` 완료, `TODO` 아직, `SKIPPED` 해당 없음 |
| `items[].doneCount` | number | `DONE` 단계 수 |

단계 상태 규칙
- 방향 선택: 채택한 방향이 있으면 `DONE`, 없으면 `TODO`.
- 활동 기록: 고른 활동이 1개 이상이고 4칸 중 "활동 과정"이 저장돼(공백이 아닌 내용) 있으면 `DONE`, 그 밖은 `TODO`.
- 과거 기록(`source: PAST`)은 방향 선택·활동 기록 모두 `SKIPPED`.
- 제출: `SUBMITTED`, `CONFIRMED`면 `DONE`, 그 밖(초안 없음, 작성 중, 수정 요청)은 `TODO`.
- 화면 요약은 "N/3 단계 완료"(해당 없음 단계는 세지 않아 과거 기록은 "1/1 단계 완료").

### 8.12 세특 활동 체크리스트 (`/api/student/record/drafts/{id}/activities`)
초안마다 이번 학기에 할 활동을 고르고 "했어요"를 체크한다. 활동 내용은 4칸에 쓰고, 한 줄 기록은 따로 두지 않는다.
- DB: `record_activity` (V11). 초안을 지우면 활동도 지운다.
- 고치는 요청(POST·PUT·DELETE)은 초안이 `DRAFT`, `REVISION_REQUESTED`일 때만 된다. 그 밖이면 400 "제출했거나 확인이 끝난 세특의 활동은 바꿀 수 없습니다. 제출을 취소한 뒤 고치세요." 제출 후에도 GET으로 볼 수는 있다.
- 없는 초안은 404 "세특을 찾을 수 없습니다.", 없거나 다른 초안의 활동은 404 "활동을 찾을 수 없습니다."

활동 객체
| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | string | 활동 ID |
| `title` | string | 활동 내용(200자 이하) |
| `source` | `"SUGGESTED"` \| `"CUSTOM"` | 제안에서 고름 / 직접 추가 |
| `suggestionKey` | string \| null | 고른 제안의 키. 직접 추가면 null |
| `careerLinked` | boolean | 희망 학과와 이어지는 활동인지(제안은 규칙으로, 직접 추가는 학생이 고름) |
| `done` | boolean | "했어요" 체크 여부 |
| `doneOn` | string \| null | 체크한 날짜 YYYY-MM-DD. 체크하지 않았으면 null |

- GET `/drafts/{id}/activities` → 200 `{ draftId, editable, directionSelected, suggestions, activities }`. `editable`은 고칠 수 있는 상태인지, `suggestions`는 제안 목록(아래), `activities`는 고른 활동(만든 순서).
- POST `/drafts/{id}/activities` → 201 활동 객체.
  - 제안 고르기: `{ "suggestionKey": "major" }`. 제목·`careerLinked`는 제안대로 저장한다. 지금 제안에 없는 키는 400 `fieldErrors.suggestionKey`("지금 고를 수 있는 활동 제안이 아닙니다."), 이미 고른 키는 400 "이미 고른 활동입니다."
  - 직접 추가: `{ "title": "...", "careerLinked": true }`. `title`은 앞뒤 공백 제거, 필수(400 `fieldErrors.title`), 200자 이하. `careerLinked`를 빼면 false. 방향을 채택하지 않아도 된다.
- PUT `/drafts/{id}/activities/{activityId}` `{ "title": "...", "careerLinked": false }` → 200 활동 객체. `careerLinked`를 빼면 그대로 둔다.
- PUT `/drafts/{id}/activities/{activityId}/done` `{ "done": true }` → 200 활동 객체. true면 오늘 날짜를 `doneOn`에 저장, false면 지운다. `done`이 없으면 400 `fieldErrors.done`.
- DELETE `/drafts/{id}/activities/{activityId}` → 204. 화면에서 고른 제안의 체크를 풀 때도 이것을 쓴다.

활동 제안(`suggestions`, 각 `{ key, title, reason, careerLinked }`)
- 규칙 기반이고 같은 입력이면 같은 결과다(AI를 쓰지 않는다). 입력: 채택한 방향, 과목, 희망 학과, 로드맵 지정, 성취율(8.7과 같은 계산).
- 채택한 방향이 없거나 과거 기록이면 빈 배열. 있으면 3개.
  - `direction`: 채택한 방향에 맞춰 탐구 질문 하나 정하고 자료 찾기(이유에 방향 제목이 들어간다).
  - 핵심·권장 과목: `major` "○○ 개념이 △△ 전공에서 쓰이는 사례 하나 찾아 직접 적용해 보기"(`careerLinked: true`).
  - 그 밖(로드맵에 없음·구분없음·희망 학과 없음): `competency` "○○ 수업 과제 하나 골라 내가 맡은 부분과 해결 과정 정리하기".
  - 세 번째: 성취율이 50% 미만이면 `basics`(개념 보강). 아니면 희망 학과가 있고 핵심·권장이 아닌 과목은 `interest`(겹치는 관심사만 가볍게, `careerLinked: true`), 그 밖은 `share`(발표·보고서로 정리).
- 화면 이름은 "로드맵·성적 기반 안내".

### 8.13 POST /api/student/record/drafts/{id}/review
참고용 점검. 저장하지 않고, 제출을 막지 않으며, 문장을 대신 쓰지 않는다. 상태와 관계없이 쓸 수 있다.
- 요청: 본문 없음(저장된 4칸으로 점검) 또는 `{ "process": "...", "result": "..." }`(화면의 아직 저장하지 않은 값으로 점검).
- 응답 200 `{ "improvements": string[], "strengths": string[] }` — "보완하면 좋은 점", "잘 쌓인 점".
- 규칙: ① 고른 활동이 있는데 "활동 과정"이 비었거나 20자 미만(공백 제외) ② "결과와 배운 점"이 비어 있음 ③ 희망 학과가 있는데 `careerLinked` 활동이 하나도 없음. 각 항목이 괜찮으면 잘 쌓인 점으로 보여 준다(했어요 체크 수도 함께).
- 점검 로직은 `RecordReviewer` 인터페이스 뒤에 있고 지금은 규칙 기반 구현(`RuleBasedRecordReviewer`)만 있다.
- 화면: 활동 체크리스트 아래(저장된 4칸 기준)와 제출 확인 단계(지금 화면의 값 기준)에 보여 준다.

### 8.14 시연용 샘플 데이터 (개발 환경 전용)
프로필 `dev`이고 `record.sample-data` 값을 줬을 때만 동작한다(그 밖에는 실행되지 않는다). backend 폴더에서 실행한다.
- 넣기: `./gradlew bootRun --args='--spring.profiles.active=dev --record.sample-data=load'`
- 지우기: `./gradlew bootRun --args='--spring.profiles.active=dev --record.sample-data=clear'`
- 데모 학생의 2학년 1학기에 확률과 통계(제출 완료), 정보(점검 안내가 보이는 작성 중), 영어Ⅰ(학과 연결 활동 없음), 물리학(방향 없음) 세특과 활동·체크를 만든다. 실제 개인정보는 없다.
- 2학년 1학기에 세특이 하나라도 있으면 넣지 않는다. 희망 학과가 없으면 소프트웨어학과로 저장하고, 있으면 바꾸지 않는다. 지우기는 2학년 1학기의 샘플 과목 4개 세특과 그 활동만 지우고 희망 학과는 그대로 둔다.

프론트: `frontend/src/modules/records/`. 진로 연결이 비어 있으면 화면이 희망 학과 이름(7장)을 기본값으로 채운다(저장 전까지는 화면에만 있음).

## 9. 성적 관리 (`/api/student/grade`)

나이스 성적표(성적증명서) PDF 또는 이미지(JPEG·PNG) 업로드, 또는 직접 입력으로 과목별 성적(원점수, 과목평균, 표준편차, 석차등급)을 관리한다. 데모 학생 고정.
- 경로 접두사는 `/api/student/grade`. JSON·ID·오류 형식은 1장과 같다.
- DB: `grade_upload`, `grade_record` (V10).
- **PDF는 전자 텍스트 PDF로 가정한다(실제 나이스 PDF 샘플로 검증하지 못함, PROGRESS.md "미정" 참고).** 스캔 이미지거나 형식이 다르면 인식이 안 될 수 있고, 그런 경우 수동 입력으로 이어간다.
- **이미지(JPEG·PNG) 업로드는 OCR(시스템 tesseract 실행 파일을 직접 호출, 한국어 언어팩 필요)로 텍스트를 뽑은 뒤 PDF와 같은 줄 단위 정규식으로 파싱한다.** 표의 "학기" 칸처럼 세로로 병합된 칸은 PDF 텍스트 추출과 달리 글자가 중간 행에 섞여 나오거나 아예 안 보일 수 있어, "국어"로 다시 시작하는 과목 행을 학기 블록의 시작으로 보는 보정 로직을 추가로 쓴다(1학기 과목이 항상 먼저 나온다고 가정). OCR 인식 품질(글자 오인식)에 따라 과목명이 깨지거나 일부 행이 통째로 인식되지 않을 수 있고, 그 경우 `unmatchedReason=NOT_FOUND`로 남거나 아예 인식 건수에서 빠진다(수동 입력으로 이어감). 레퍼런스 성적표 이미지로 16행 중 15행 인식, 그중 2행이 credit 모듈에 실제로 반영됨을 확인했다(PROGRESS.md 참고).
- **credit 모듈 반영(설계 결정)**: 저장(추가·수정, PDF·이미지 인식 포함)할 때마다 `studentId + gradeYear + term + 과목명(catalog.name 또는 customName)`으로 `credit_student_course`를 찾는다. 찾으면 그 과목의 기존 `credit_assessment` 전체를 `score = round(rawScore / 100 × maxScore)`로 다시 쓴다(종류·제목·가중치·만점·날짜는 그대로). 가중치 합 규칙은 깨지지 않고, 결과 성취율이 성적표 원점수와 같아진다. 매칭된 과목에 평가가 하나도 없으면 반영하지 않는다(가중치 100%짜리 평가를 학생도 모르게 새로 만들지 않기 위함).
- **학점제에 등록되지 않은 과목 자동 등록(설계 결정)**: `credit_student_course`에서 못 찾으면 표준 과목 목록(`credit_course_catalog`)에서 같은 이름을 찾는다. 있으면 그 이름으로 `credit_student_course`를 새로 등록하고(학점 4, 지필 60%/수행 40%, 성취도+5등급 표기, 이수 상태 완료로 기본값 — 학교 편성 정보가 성적표에 없어 임의로 정함, PROGRESS.md "미정" 참고) 평가 1건("성적표 반영", 지필 60%, 만점 100, 점수=원점수)을 만들어 그대로 반영한다. 표준 과목 목록에도 없으면(비표준 과목명, 또는 전문교과처럼 `credit_student_course`가 아직 지원하지 않는 유형) `NOT_FOUND`로 남긴다.
- **중복 저장은 갱신**: 같은 학기에 같은 과목명이 PDF·이미지로 다시 인식되거나 같은 과목을 다시 직접 입력하면(`(student_id, grade_year, term, subject_name)` 유니크) 새로 만들지 않고 기존 값을 덮어쓴다(그리고 credit 반영도 다시 시도한다).
- 레코드를 수정·삭제해도 이미 반영된 credit 점수는 되돌리지 않는다(PROGRESS.md "미정").

값
| 필드 | 값 |
|---|---|
| `source` | `PDF`(PDF·이미지 업로드로 인식 — 파일 형식이 아니라 업로드 출처를 뜻함), `MANUAL`(직접 입력·수정) |
| `appliedToCredit` | `true`면 credit 모듈에 반영됨 |
| `unmatchedReason` | `NOT_FOUND`(학점제에도 표준 과목 목록에도 없음), `AMBIGUOUS`(같은 과목이 여러 건), `NO_ASSESSMENT`(매칭은 됐지만 반영할 평가 없음), `null`(반영됨, 또는 원점수가 없어 반영을 시도하지 않음) |

응답 객체(모든 API 공통)
| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | string | |
| `gradeYear` | number | 1~3 |
| `term` | number | 1 또는 2 |
| `subjectName` | string | |
| `rawScore` | number \| null | 0~100 |
| `subjectAverage`, `stdDev` | number \| null | |
| `gradeLevel` | number \| null | 1~9 |
| `source`, `appliedToCredit`, `unmatchedReason` | | 위 표와 같음 |
| `matchedCourseId` | string \| null | 반영된 `credit_student_course.id` |

### 9.1 POST /api/student/grade/uploads
나이스 성적표 PDF 업로드(multipart, 필드명 `file`). 파일은 파싱 후 버리고 메타만 `grade_upload`에 남긴다. 같은 학기·과목이 이미 있으면 값을 덮어쓴다. 응답 201.
- 파일이 없으면 400 `fieldErrors.file`: "PDF 파일을 선택하세요."
- 읽을 수 없는 파일이면 400 `fieldErrors.file`: "PDF 파일을 읽을 수 없습니다."
- 10MB를 넘으면 400 "파일 크기가 너무 큽니다."

응답 200
```json
{
  "uploadId": "1",
  "recognizedCount": 1,
  "failedCount": 0,
  "records": [
    {
      "id": "3", "gradeYear": 1, "term": 2, "subjectName": "공통수학1",
      "rawScore": 95, "subjectAverage": 66.7, "stdDev": 8.0, "gradeLevel": 1,
      "source": "PDF", "appliedToCredit": false, "unmatchedReason": "NOT_FOUND", "matchedCourseId": null
    }
  ]
}
```

### 9.2 GET /api/student/grade/records?gradeYear=1&term=1
학기별 성적 목록(등록 순서). `gradeYear`, `term`이 없으면 400.

### 9.3 POST /api/student/grade/records
직접 추가. 응답 201.

요청
| 필드 | 필수 | 설명 |
|---|---|---|
| `gradeYear` | 예 | 1~3 |
| `term` | 예 | 1 또는 2 |
| `subjectName` | 예 | 과목명(앞뒤 공백 제거) |
| `rawScore`, `subjectAverage`, `stdDev`, `gradeLevel` | 아니오 | 비우면 null |

검증과 실패 응답
| 조건 | 응답 |
|---|---|
| `gradeYear`가 1~3이 아님 | 400 `fieldErrors.gradeYear`: "학년은 1~3 중 하나여야 합니다." |
| `term`이 1·2가 아님 | 400 `fieldErrors.term`: "학기는 1 또는 2여야 합니다." |
| `subjectName`이 비어 있음 | 400 `fieldErrors.subjectName`: "과목명을 입력하세요." |
| 같은 학기에 같은 과목명이 이미 있음 | 400 `fieldErrors.subjectName`: "이미 등록된 과목입니다." |
| `rawScore`가 0~100 밖 | 400 `fieldErrors.rawScore`: "원점수는 0~100 사이여야 합니다." |
| `stdDev`가 음수 | 400 `fieldErrors.stdDev`: "표준편차는 0 이상이어야 합니다." |
| `gradeLevel`이 1~9 밖 | 400 `fieldErrors.gradeLevel`: "등급은 1~9 중 하나여야 합니다." |

요청 예시
```json
{ "gradeYear": 1, "term": 1, "subjectName": "공통국어1", "rawScore": 90, "subjectAverage": 75.5, "stdDev": 10.2, "gradeLevel": 2 }
```
응답 201 (credit에 등록된 과목이라 반영됨)
```json
{
  "id": "1", "gradeYear": 1, "term": 1, "subjectName": "공통국어1",
  "rawScore": 90, "subjectAverage": 75.5, "stdDev": 10.2, "gradeLevel": 2,
  "source": "MANUAL", "appliedToCredit": true, "unmatchedReason": null, "matchedCourseId": "1"
}
```

### 9.4 PUT /api/student/grade/records/{recordId}
직접 수정. `gradeYear`, `term`, `subjectName`은 보내도 무시한다(과목 정체는 바꿀 수 없다). 검증은 9.3과 같음(점수 항목만). 응답 200, 없으면 404 "성적을 찾을 수 없습니다."

### 9.5 DELETE /api/student/grade/records/{recordId}
삭제. 응답 204. 없으면 404 "성적을 찾을 수 없습니다."

프론트: `frontend/src/modules/grades/`.
