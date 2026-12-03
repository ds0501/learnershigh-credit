## 작업 로그 (최신이 위)
형식:
### 날짜 — 제목
- 한 일:
- 바뀐 파일:
- 확인 결과(확인하지 못한 것 포함):
- 결정과 이유:
- 막힌 점:
- 다음 할 일:

### 2026-12-03 — 세특 활동 영역 UI 다듬기
- 한 일: 활동 제안 줄 왼쪽에 체크박스와 "고르기" 라벨, 고른 제안은 "고름"과 강조 테두리(체크를 풀면 고른 활동에서 빠지는 동작은 그대로). 고른 활동 줄에 체크박스와 "했어요" 라벨, 상태는 "아직 안 했어요" 또는 체크한 날짜. 줄을 flex-wrap으로 바꿔 수정·삭제 버튼이 내용을 밀어 자르지 않게 하고, 640px 이하에서는 활동 내용이 한 줄을 다 쓰고 체크·날짜·버튼은 다음 줄로. 현황판 요약은 제출(SUBMITTED) 과목만 "제출 완료"(rowSummary)
- 바뀐 파일: frontend/src/modules/records/ActivityPanel.tsx, ProgressBoard.tsx, labels.ts, labels.test.ts, Records.module.css
- 확인 결과: vitest 86개, build, lint 통과, package-lock.json 변경 없음. 로컬 서버(8081)와 임시 vite(5174)를 띄워 헤드리스 Edge로 1280·375px 캡처: 라벨이 보이고 가로 넘침 없음. 2학년 1학기 세특이 이미 DB에 있어서 샘플 load는 건너뛰었고(실행기 안전장치), 데이터는 바꾸지 않음. 서버와 임시 설정은 정리함. 브라우저에서 직접 눌러 보는 확인은 못 함
- 결정과 이유: 로직·API는 바꾸지 않음. 확인 완료(CONFIRMED)·과거 기록은 기존대로 단계 수 요약(요청 범위가 "제출 상태")
- 막힌 점: 없음
- 다음 할 일: 브라우저에서 고르기·했어요 체크 직접 확인

### 2026-12-03 — 세특 3단계와 활동 체크리스트
- 한 일: 진행 단계를 방향 선택→활동 기록→제출 3단계로 바꿈("준비 중" 삭제, 과거 기록은 방향 선택·활동 기록 해당 없음). 활동 기록 완료 = 고른 활동 1개 이상 + "활동 과정" 저장. 방향을 채택한 초안에 규칙 기반 활동 제안 3개(ActivitySuggestions, 핵심·권장은 전공 적용, 그 밖은 과목 역량 중심, 성취율 50% 미만이면 개념 보강), 고르기·직접 추가·수정·삭제·"했어요" 체크(날짜 저장). 참고용 점검(RecordReviewer 인터페이스 + RuleBasedRecordReviewer: 활동 과정 비었거나 20자 미만, 결과와 배운 점 비어 있음, 학과 연결 활동 없음)을 체크리스트 아래와 제출 확인 단계에 표시(제출은 막지 않음). 현황판 한 줄에 과목·3단계 막대·상태 배지·최근 수정일을 넣고 카드 목록 제거. dev 프로필 전용 샘플 데이터 실행기(RecordSampleDataRunner, load/clear)
- 바뀐 파일: database/migrations/V11__create_record_activity.sql(신규); backend record/entity RecordActivity·ActivitySource, repository RecordActivityRepository, dto ActivitySuggestion·RecordActivityResponse·RecordActivityBoardResponse·RecordActivityRequest·ActivityDoneRequest·RecordReviewRequest·RecordReviewResponse, service ActivitySuggestions·RecordActivityService·RecordReviewer·RuleBasedRecordReviewer·ReviewInput·RecordSampleDataRunner, controller RecordActivityController(이상 신규), RecordProgressService·RecordProgressResponse·RecordGuidelineService(buildContext를 public으로) 수정, 테스트 RecordActivityServiceTest(신규)·RecordProgressServiceTest; frontend records ActivityPanel(신규)·ProgressBoard·StudentRecordPage·DraftEditor·api·types·labels·labels.test·Records.module.css; docs/api-contract.md 8.11 갱신·8.12~8.14 추가, PROGRESS.md
- 확인 결과: ./gradlew test 146개 통과. vitest 85개, build, lint 통과(node_modules의 @vitest 패키지가 또 빠져 있어 npm install 후 통과, package-lock.json 되돌림). 로컬 MySQL에서 8081로 서버 실행: V11 적용, 샘플 load로 4과목 생성, /progress·/activities·/review와 추가·수정·체크·해제·삭제·중복·제출 후 거부·404를 실제 호출로 확인, 기존 저장→제출→제출 후 저장 거부→제출 취소 흐름 정상. 임시 vite(5174)+헤드리스 Edge로 현황판·활동 체크리스트·제출 전 점검·제출 후 보기 전용 화면을 1280·375px 캡처해 확인(가로 넘침 없음). clear로 샘플 삭제 확인, dev 프로필 없이 load를 줘도 실행되지 않음 확인. 서버·임시 설정은 정리함. 브라우저에서 직접 클릭해 보는 확인은 못 함
- 결정과 이유: 활동은 초안에 딸리므로 초안이 생긴 뒤(방향 채택 또는 첫 저장)부터 고를 수 있게 함. 직접 추가한 활동의 학과 연결 여부는 학생이 체크(문구로 추측하지 않음). 점검은 저장된 4칸 기준(체크리스트)과 화면 값 기준(제출 확인) 두 곳. 과거 기록에는 체크리스트를 두지 않음. 샘플은 데모 학생의 2학년 1학기에만 넣고, 그 학기에 세특이 있으면 넣지 않아 지울 때 학생 데이터를 건드리지 않게 함. 초안 저장·제출·제출 취소 코드(RecordDraftService, DraftEditor의 persist·submit·withdraw)는 바꾸지 않음
- 막힌 점: 없음
- 다음 할 일: 브라우저에서 활동 고르기·체크·직접 추가를 직접 눌러 확인, "미정"의 점검 기준 정하기

### 2026-12-03 — 방향 3안 문구·줄바꿈 다듬기
- 한 일: ① 방향 카드(.guidelinePanel)와 채택한 방향 블록(.guideline)에 word-break: keep-all, overflow-wrap: break-word(하위 카드·목록·근거·본문에 상속). ② 고정 안내 이유 문장에서 로드맵 지정 여부·대학 수 문장을 뺌(근거 블록에만). ③ 학과 연결 강도 분리: 핵심·권장 과목은 1안 "학과 공부의 바탕이 되는 과목이라…", 2안 "○○ 내용을 △△ 전공 문제에 적용해 보기". 로드맵에 없거나 구분없음인 과목은 1안 "○○에서 키운 탐구 역량을 기록으로", 2안 "○○에서 키운 역량을 구체적으로 남기기"(학과 연결은 겹치는 관심사만 가볍게). "잇는 탐구 주제" 표현 삭제. AI 시스템 프롬프트에도 같은 규칙 3줄 추가
- 바뀐 파일: backend record/service/FallbackGuidelines·GuidelineContext(isKeySubject)·ClaudeGuidelineAiClient, 테스트 RecordGuidelineServiceTest; frontend records/Records.module.css; docs/api-contract.md 8.7(규칙·예시 갱신)
- 확인 결과: ./gradlew test 126개 통과(옛 문구 테스트 2개 수정, 4개 추가). vitest 83개, build, lint 통과. 실제 CSS로 만든 정적 페이지를 headless Edge 300px 폭으로 캡처해 단어 중간 줄바꿈이 없음을 봄. 실제 앱 화면·실제 AI 응답은 확인 못 함(DB 미실행, 키 없음)
- 결정과 이유: 구분없음(UNSPECIFIED)은 학과가 핵심·권장으로 꼽지 않은 과목이라 로드맵에 없는 과목과 같은 "과목 역량 중심" 문구로 둠. 희망 학과가 없을 때 1안 "희망 학과가 아직 없어 과목 자체에 집중했어요."는 로드맵 지정 문장이 아니라 그대로 둠
- 막힌 점: 없음
- 다음 할 일: DB를 띄우고 핵심 과목·로드맵에 없는 과목 각각에서 방향 추천 화면 확인

### 2026-12-03 — 세특 진행 현황판 정렬 수정
- 한 일: 행마다 단계 막대 시작 위치·폭이 달랐던 문제 수정. 원인은 행별 grid의 상태 열이 auto라 배지 글자 길이에 따라 폭이 달라진 것, 그리고 로드맵 행의 왼쪽 테두리(3px)가 막대를 2px 밀어낸 것. 과목명·상태 열을 CSS 변수(--progress-subject-width 200px, --progress-status-width 172px) 고정 열로 바꾸고, 로드맵 강조는 테두리 대신 안쪽 그림자로 바꿈. 900px 이하에서는 과목명 열 140px, 640px 이하에서는 과목명·상태(150px 고정) 한 줄 + 막대 아래 줄 전체 폭
- 바뀐 파일: frontend/src/modules/records/Records.module.css
- 확인 결과: 실제 CSS 파일로 만든 정적 페이지(행 5개, 긴 과목명·배지 5종)를 headless Edge로 1280·800·375px 폭에서 캡처해 막대 시작·폭이 모든 행에서 같고 가로 넘침이 없음을 봄(375px는 headless 최소 창 폭 때문에 375px 컨테이너로 확인). vitest 83개, build, lint 통과. 실제 앱 화면은 DB 미실행으로 확인 못 함
- 결정과 이유: 행마다 독립 grid라 auto 열로는 정렬을 맞출 수 없어 고정 열 사용. 좁은 화면에서 "방향 선택"은 말줄임(마우스를 올리면 전체 이름)
- 막힌 점: 없음
- 다음 할 일: DB를 띄우고 실제 화면에서 현황판 확인

### 2026-12-03 — 세특 근거 표시와 진행 현황판
- 한 일: ① 방향 3안마다 "왜 이 방향인지" 근거 1~3줄(basis)을 서버 규칙으로 만든다(GuidelineBasis). 희망 학과·로드맵 지정(핵심·권장·구분없음, 조사 대학 수), 현재 성취율, 이수 위험·주의를 쓰고 없는 항목은 뺀다. AI 성공·실패와 관계없이 같은 근거. 화면 이름 "로드맵·성적 기반 안내", 채택하면 guidelineDetail에 함께 저장. ② GET /api/student/record/progress: 과목별 5단계(방향 선택→활동→기록→점검→제출) 상태. 활동·기록·점검은 준비 중, 과거 기록의 방향 선택은 해당 없음. 세특 화면 위에 진행 현황판(단계 막대, 상태 배지, 희망 학과 핵심·권장 배지, 누르면 기존 상세)
- 바뀐 파일: backend record/dto/GuidelineSuggestion·RecordProgressResponse(신규), record/service/GuidelineContext·GuidelineBasis(신규)·SubjectRoadmapFinder(신규)·RecordGuidelineService·ClaudeGuidelineAiClient·RecordProgressService(신규), record/controller/RecordProgressController(신규), 테스트 RecordGuidelineServiceTest·RecordProgressServiceTest(신규); frontend records/types·api·labels·labels.test·GuidelinePanel·ProgressBoard(신규)·StudentRecordPage·Records.module.css; docs/api-contract.md 8.7(basis 설명)·8.11(신규)
- 확인 결과: 백엔드 ./gradlew test 123개 통과. 프론트 vitest 83개 통과, npm run build·lint 통과(처음엔 node_modules에 @vitest/runner 등이 빠져 있어 npm install로 채운 뒤 통과, package-lock.json은 되돌림). 실제 서버 확인은 못 함(MySQL이 떠 있지 않아 8081 bootRun 실패). 화면 확인 못 함
- 결정과 이유: 근거는 AI 결과가 아니라 서비스에서 붙인다(AI 유무와 관계없이 같아야 해서). 성취율·이수 위험은 학점 현황 계산(CreditCalculationService)을 그대로 쓰고 저장하지 않는다. 진행도는 새 테이블 없이 계산. 초안 저장·제출·제출 취소 코드(RecordDraftService, DraftEditor)는 고치지 않았다
- 막힌 점: 로컬 MySQL 미실행으로 실제 API 확인 못 함
- 다음 할 일: DB를 띄우고 /progress와 방향 추천 basis를 실제 데이터로 확인, 활동·기록·점검 단계에 연결할 데이터 정하기

### 2026-11-29 — 성적 관리: 이미지 업로드(OCR) 추가
- 한 일: "PDF 외 JPEG·PNG도 텍스트 추출해서 PDF와 동일 기능" 요청. 사용자가 docs/references에 성적표 이미지("2학년 학생부 성적표.png", 로컬 전용·커밋 안 됨)를 가져옴. 백엔드에 GradeImageParsingService 신규 추가: 이미지 업로드를 시스템 tesseract 실행 파일(ProcessBuilder 직접 호출, `-l kor+eng --tessdata-dir`)로 OCR한 뒤, GradePdfParsingService의 줄 단위 정규식 패턴(GROUP_LABEL·SUBJECT_LINE 등)을 package-private으로 열어 그대로 재사용해 파싱(코드 중복 없이 공유). PDF와 달리 "학기" 칸(8개 과목 행에 걸친 세로 병합 칸)이 OCR에서는 PDF 텍스트 추출처럼 단독 줄로 안 나오고 중간 행에 숫자가 섞여 나오거나 아예 안 보여서, ① 과목 데이터 줄 맨 앞에 붙은 학기 숫자를 떼어 반영(LEADING_TERM_DIGIT), ② "국어"로 다시 시작하는 행이 나오면 다음 학기 블록 시작으로 보고 학기를 1→2로 넘기는 보정(나이스 성적표는 항상 1학기 먼저, 국어로 시작한다는 전제)을 추가로 둠. GradeUploadService는 content-type/확장자로 PDF·이미지(JPEG·JPG·PNG)를 구분해 각각의 파싱 서비스로 분기(검증 메시지도 갱신). frontend: PdfUploadPanel을 GradeUploadPanel로 이름 바꾸고(더는 PDF 전용이 아님), accept 속성에 이미지 확장자 추가, 안내 문구·버튼 텍스트 갱신, uploadGradePdf→uploadGradeFile. source="PDF" 값은 "업로드 출처"를 뜻하는 것으로 두고 이미지 업로드에도 그대로 씀(파일 형식 구분 아님, DB 마이그레이션 불필요하게 하려고 내린 결정)
- 바뀐 파일: backend/build.gradle.kts, application.yml(grade.ocr.tesseract-path·tessdata-path), grade/service/GradeImageParsingService.java(신규), GradePdfParsingService.java(패턴 package-private으로 변경), GradeUploadService.java(파일 타입 분기), GradeRecord.java(주석), GradeController.java(주석), frontend/src/modules/grades/(api.ts, GradesPage.tsx, components/GradeTable.tsx, components/PdfUploadPanel.*→GradeUploadPanel.*로 rename), README.md(tesseract 설치 안내), docs/api-contract.md(9장), docs/PROGRESS.md, docs/WORKLOG.md
- 확인 결과:
  - **Tess4J(JNA 바인딩)를 먼저 시도했으나 실패**: 처음엔 net.sourceforge.tess4j:tess4j:5.16.0을 추가해 구현(brew install tesseract tesseract-lang로 시스템 설치). 여러 문제를 순서대로 고쳤지만(① JNA가 libtesseract.dylib를 못 찾는 UnsatisfiedLinkError → jna.library.path 지정, ② doOCR(BufferedImage)가 DPI 메타데이터를 잃어 "Invalid resolution 1dpi" → doOCR(File)로 전환, ③ Tess4J가 파일 포맷을 확장자로 판단 → 임시 파일에 원래 확장자 유지) 최종적으로 **Tess4J로 OCR한 결과가 항상 완전히 깨짐**(예: "회(역 덕", "기술ㆍ가정/제2외 |" 같은 의미 없는 조각만 나옴)을 확인. Spring 앱 밖에서 Tess4J만 단독으로 돌리는 JUnit 테스트(ManualTess4jDebugTest, 작업 후 삭제)로도 같은 깨진 결과가 재현돼 Spring/우리 코드 문제가 아니라 Tess4J 자체(이 tesseract 5.5.5 Apple Silicon bottle과의 조합) 문제로 확인. 같은 파일을 `tesseract` CLI로 직접 돌리면(OEM·DPI 등 아무 옵션 없이) 표가 정상적으로 읽힘(md5로 파일이 동일함도 확인). 사용자에게 상황을 보고하고 ProcessBuilder로 전환하기로 결정
  - ProcessBuilder 전환 후 실제 백엔드(8080)에 실제 이미지 업로드 → 16행 중 15행 인식(원점수/평균/표준편차/등급 모두 정확), 학기 배정 전부 정확(1학기 8행·2학기 8행, 보정 로직이 "문학" 행에서 정확히 1→2로 전환되는 것 확인). 인식 안 된 1행은 OCR이 "63.1(17.2)"의 여는 괄호를 통째로 날려 "63.107.2)"로 만들어 정규식이 아예 매치 안 된 경우(수치 자체가 OCR로 뭉개진 것, 로직 문제 아님). 인식된 15행 중 "문학"·"영어 독해와 작문" 2행은 2022개정 표준 과목 목록과 이름이 정확히 일치해 credit에 실제 반영됨(성취율 89.0/82.0 확인, 2026-11-26에 같은 파일의 PDF로 이미 자동 등록된 과목이라 중복 생성 없이 그대로 반영). 나머지는 OCR이 교과명·괴목명을 깨뜨렸거나(한국지리·중국어Ⅰ·한문Ⅰ 등) 2015개정 로마숫자 과목명(수학Ⅰ·영어Ⅰ·화학Ⅰ·생명과학Ⅰ)이라 NOT_FOUND(기존 PDF 경로와 같은 한계, 새로 생긴 문제 아님)
  - 실제 PDF 재업로드(docs/references의 같은 내용 PDF)로 회귀 확인: 16/16 그대로 인식(이미지 경로 추가가 PDF 경로에 영향 없음 확인). 지원하지 않는 파일(txt) 업로드 시 "PDF 또는 이미지(JPG, PNG) 파일만 업로드할 수 있습니다." 400 확인
  - 백엔드 `./gradlew build`(기존 테스트 전부 통과 + 신규 GradeImageParsingServiceTest 3개, 실제 OCR 결과 문자열을 그대로 입력값으로 써서 학기 배정·쉼표→마침표 보정을 검증), 프론트 `npm run build`·`npm run lint`·`npm test`(81개) 통과
  - 테스트 중 만든 grade_record 28건(id 60~87, grade_year=2)은 DB에서 직접 지움. grade_upload 로그(id 10~20)는 기존 관례대로(2026-11-26 로그도 안 지움) 안 지우고 남겨 둠. credit_assessment(과목 36·37)는 이미지·PDF 양쪽에서 같은 원점수로 재반영돼 값이 2026-11-26에 이미 확정된 값과 동일함을 확인하고 되돌리지 않음
  - 확인 못 함: 브라우저 확장 미연결로 화면에서 실제 파일 선택·업로드 버튼을 직접 눌러 확인 못 함(기존 제약과 동일). 다른 실제 성적표 이미지(다른 해상도·폰트·스캔 품질)로는 검증 못 함. "국어로 재시작=다음 학기" 휴리스틱이 안 맞는 레이아웃(과목 4개 미만 학기 등)이 있는지도 확인 못 함
- 결정과 이유: Tess4J보다 ProcessBuilder+시스템 tesseract CLI를 선택 — Tess4J는 라이브러리 버그로 보이는 문제를 이 환경에서 해결하지 못했고(다른 tess4j/tesseract 버전 조합이면 될 수도 있으나 미확인), CLI는 이미 실제 파일로 정상 동작을 확인했음. source="PDF" 값을 이미지 업로드에도 그대로 씀 — "업로드로 인식" vs "직접 입력"을 구분하는 값이지 파일 형식을 구분하는 값이 아니라고 판단, DB 마이그레이션(V10 CHECK 제약 변경)을 피함
- 막힌 점: Tess4J 디버깅에 시간을 많이 씀(JNA 네이티브 라이브러리 로딩 → DPI 메타데이터 손실 → 파일 포맷 판단 → OCR 엔진 모드까지 순서대로 원인을 좁혀갔지만 결국 Tess4J 자체 문제로 결론, 더 깊이 파면 JNA/leptonica 픽셀 버퍼 처리까지 내려가야 해서 사용자와 상의해 CLI 호출로 전환)
- 다음 할 일: 다른 실제 성적표 이미지(다른 해상도·폰트·스캔 품질, 과목 4개 미만인 학기 등)로 "국어로 재시작=다음 학기" 휴리스틱이 계속 맞는지 추가 검증. 커밋

### 2026-11-26 — 성적 관리: 직접 입력에도 과목명 검색
- 한 일: 성적 직접 입력 폼의 과목명 칸을 자유 입력 + 검색으로 바꿈. credit 모듈의 표준 과목 목록 API(`GET /api/student/credit/catalog?query=`)를 그대로 호출(코드 import 없이 API 경로만 공유, 모듈 분리 유지)해서, 과목명을 타이핑하면 CourseRegisterModal(학점 현황의 신규 과목 등록 모달)과 같은 모양의 드롭다운으로 검색 결과를 보여 주고 고르면 그 이름이 그대로 들어간다. 목록에 없는 과목명을 직접 쳐서 저장하는 것도 그대로 된다(강제 선택 아님). 수정(editing) 중엔 과목명을 못 바꾸니 검색도 안 뜨게 함
- 바뀐 파일: frontend/src/modules/grades/api.ts(searchCourseCatalog), types.ts(CatalogItem), labels.ts(CATALOG_COURSE_TYPE_LABEL), components/GradeRecordForm.tsx·module.css(검색 드롭다운)
- 확인 결과: 프론트 npm run build·lint·test(81개) 통과. 백엔드 catalog 검색 API를 curl로 재확인(한글 쿼리는 꼭 퍼센트 인코딩해야 함 — 브라우저 fetch는 자동으로 하니 문제없음, curl 수동 테스트에서만 주의). 브라우저 확장 미연결로 화면에서 드롭다운이 실제로 뜨는지는 직접 못 눌러봄(기존 제약)
- 결정과 이유: credit 모듈의 CatalogItem 타입과 검색 UI를 그대로 import하지 않고 grades 쪽에 똑같이 다시 둠(모듈 분리 원칙, 기존 StateMessage·SemesterTabs도 같은 방식)
- 막힌 점: 없음
- 다음 할 일: 브라우저에서 직접 검색·선택 눌러서 확인

### 2026-11-26 — 성적 관리: 미등록 과목 자동 등록, 과목명 공백 파싱 수정
- 한 일: 사용자 요청 두 가지. ① "성적표 인식 과목이 학점제에 등록 안 돼 있으면 표준 과목 목록에서 찾아 신규 등록" — GradeCreditSyncService에 tryAutoRegister 추가: `credit_student_course`에 없으면 `credit_course_catalog`에서 같은 이름을 찾아(파일 수정 없이 기존 리포지토리로 인메모리 필터링) 새 `credit_student_course`(학점4·지필60/수행40·완료 상태 등 기본값, PROGRESS.md 미정)를 만들고 평가 1건("성적표 반영")을 넣어 반영. 전문교과(SPECIALIZED)는 `credit_student_course`의 DB CHECK 제약에 없어 등록하면 깨지므로 건너뜀. ② "동일 학기 동일 성적표 중복 저장 시 갱신" — 확인해 보니 이미 구현돼 있었음(유니크 키로 기존 레코드를 찾아 upsert). 이 과정에서 실제 발급본 테스트를 다시 돌리다가 **과목명에 공백이 들어간 경우를 못 읽는 버그**를 발견("영어 독해와 작문"을 교과 "영어"만 떼어낸 뒤 과목명도 "영어"로 잘못 읽음) — GradePdfParsingService의 SUBJECT_LINE을 "원점수/평균(편차) 숫자 패턴 앞까지 통째로 잡고(prefix), 끝에 공백+숫자로 붙은 단위수만 떼어내는" 방식으로 다시 짜서 수정
- 바뀐 파일: backend/.../grade/service/GradeCreditSyncService.java(tryAutoRegister), backend/.../grade/service/GradePdfParsingService.java(SUBJECT_LINE·TRAILING_UNIT_COUNT), backend/src/test/.../grade/service/GradeCreditSyncServiceTest.java(신규), backend/src/test/.../grade/service/GradePdfParsingServiceTest.java(공백 과목명 케이스 추가), frontend/src/modules/grades/labels.ts(NOT_FOUND 문구), docs/api-contract.md(9장), docs/WORKLOG.md
- 확인 결과:
  - 단위 테스트: GradePdfParsingServiceTest 7개, 신규 GradeCreditSyncServiceTest 7개(기존 덮어쓰기·NO_ASSESSMENT·AMBIGUOUS 포함) 모두 통과. `./gradlew build` 통과
  - 실제 백엔드로 그 실제 발급본 PDF를 다시 업로드 → "영어 독해와 작문"이 이제 정확히 그 이름으로 잡히고, "영어Ⅰ"·"문학"·"영어 독해와 작문" 3과목이 표준 과목 목록에 있어 자동 등록되어 credit에 반영됨(성취율이 각각 78.0/89.0/82.0으로 원점수와 일치 확인). 나머지 13과목(독서·수학Ⅰ·화학Ⅰ 등)은 이 파일이 2015개정 과목명(Ⅰ·Ⅱ 로마숫자)을 쓰는데 이 프로젝트의 표준 과목 목록은 2022개정 이름(화학·생명과학·중국어 등 로마숫자 없음)이라 이름이 안 맞아 NOT_FOUND — 파싱·자동등록 로직은 정상, 교육과정 개정판 차이로 인한 별개 문제(PROGRESS.md 미정에 기록). 중복 저장(같은 파일 두 번 업로드)도 재확인: 과목이 새로 중복 생기지 않고 같은 credit 과목(id 그대로)에 다시 반영됨
  - 중간에 백엔드를 여러 번 재시작하며 생긴 테스트 흔적(이전 코드로 만들어진 "영어"라는 잘못된 레코드 등)을 DB에서 직접 찾아 정리함. 정리 중 2026-11-10에 이미 있던 "확률과 통계"(2학년 1학기, 성취율 98.0) 데모 데이터를 내가 만든 것과 혼동하지 않도록 구분해서 그대로 남겨 둠(지우지 않음)
  - 확인 못 함: 2015개정/2022개정 과목명이 다른 경우(수학Ⅰ↔대수 등) 매칭해 줄지는 이번 범위 밖(아래 미정)
- 결정과 이유: 자동 등록 기본값(학점4, 지필60/수행40, 완료 상태)은 CourseRegisterModal(프론트 수동 등록 모달)의 기본값과 똑같이 맞춤 — 성적표에는 학교 편성 정보가 없어 임의로 정할 수밖에 없고, 기존 수동 등록 흐름과 다르게 가면 더 헷갈릴 것 같아서. 전문교과는 DB 제약 때문에 이번에 등록 대상에서 제외
- 막힌 점: 백엔드를 반복해서 재시작하며 테스트하는 과정에서 어떤 업로드가 어느 버전 코드로 실행됐는지 섞여서, DB를 직접 조회해 원인(과목명 공백 파싱 버그)과 흔적을 찾아야 했음
- 다음 할 일: 2015개정/2022개정 과목명 차이를 어떻게 다룰지 정하기(그대로 NOT_FOUND로 둘지, 매핑表를 만들지), 정부24 원본 PDF로 재확인

### 2026-11-26 — 성적 관리: 실제 발급본 일부로 파싱 규칙 맞춤
- 한 일: 사용자가 docs/references에 실제 학생부 발급본 일부("2학년 교과학습발달상황 - Claude.pdf", 로컬 전용·커밋 안 됨)를 가져와 업로드가 인식이 안 된다고 확인 요청. PDFBox로 텍스트를 뽑아보니 표를 줄 단위로 추출하면서 ① 학년이 "[2학년]"처럼 괄호로, 학기는 "1"/"2" 숫자 한 줄로 따로 나오고(학기 칸이 세로로 합쳐진 칸이라 값이 한 번만 나옴) ② 교과명이 길면("기술·가정/제2외국어/한문/교양" 등) 줄바꿈되어 그 다음 과목 데이터 줄에는 교과명이 전혀 안 붙는 것을 확인. GradePdfParsingService에 GRADE_YEAR_ONLY("[N학년]"/"N학년" 단독 줄)와 TERM_ONLY(학년을 먼저 찾은 뒤에만 숫자 한 줄을 학기로 인정)를 추가하고, currentTerm도 null이면 데이터 줄을 건너뛰게 함(이전엔 학기 없이도 통과돼 term이 null로 들어갈 수 있는 버그였음). 교과명 줄바꿈 케이스는 원래 GROUP_LABEL 로직 없이도(교과명이 그 줄에 없으니) 과목명만 그대로 잡혀 추가 수정 없이 통과
- 바뀐 파일: backend/.../grade/service/GradePdfParsingService.java(GRADE_YEAR_ONLY, TERM_ONLY 추가), backend/src/test/.../grade/service/GradePdfParsingServiceTest.java(parsesRealExportedTableLayout 추가, 실제 추출 텍스트를 그대로 입력값으로 씀), docs/WORKLOG.md
- 확인 결과:
  - 단위 테스트 6개 통과(새 1개), ./gradlew build 통과
  - 실제 백엔드로 그 실제 PDF 파일을 그대로 업로드 → 16건(2학년 1·2학기 각 8과목) 전부 인식(실패 0), 교과명이 줄바꿈된 한국지리·중국어Ⅰ·한문Ⅰ도 과목명·점수 정확히 인식(한국지리 1학기 원점수 88, 등급 3 확인). 데모 DB에 2학년 과목이 없어 16건 모두 NOT_FOUND(매칭 문제이지 파싱 문제 아님, 정상)로 appliedToCredit=false — credit_assessment는 건드려지지 않아 복원 불필요. 만든 레코드(id 10~25)만 지움
  - 확인 못 함: 이 파일의 출처 문구("※ 양식 예시용 가상 데이터입니다", 하단에 claude.ai 채팅 링크 흔적)로 보아 정부24가 아니라 웹페이지를 PDF로 인쇄한 가상 예시임. 실제 정부24 발급 PDF의 폰트·레이아웃이 완전히 같은지는 여전히 확인 못 함
- 결정과 이유: 학기 숫자 단독 줄을 "학년을 먼저 찾은 뒤에만" 인정하도록 제한(교과 없이 시작하는 과목 데이터 줄 등 엉뚱한 한 글자 줄을 학기로 잘못 읽지 않기 위함)
- 막힌 점: 없음
- 다음 할 일: 정부24에서 직접 내려받은 원본 PDF로도 같은 방식이 통하는지 확인

### 2026-11-26 — 성적 관리: 교과/과목 분리 파싱과 샘플 PDF
- 한 일: 나이스 성적표 실제 양식을 웹 검색으로 확인(교과학습발달상황은 "교과"(국어·수학 등 상위 분류)와 "과목"(공통국어1 등)이 별도 칸, "원점수/과목평균(표준편차)·성취도(수강자수)·석차등급" 구성, 수강자수 13명 이하는 석차등급 대신 '·'). 기존 파서가 줄 맨 앞 토큰을 무조건 과목명으로 읽어 교과명이 먼저 오면 잘못 읽는 문제를 발견해 수정: GradePdfParsingService에 보통교과(군) 이름 목록(GROUP_LABEL)을 두고, 줄 맨 앞에 그 이름이 단독으로 오면 걷어낸 뒤 그 다음 토큰을 과목명으로 잡음(교과 없이 과목명으로 시작하는 줄도 그대로 지원). 실제 양식(교과·과목·단위수 칸 포함)에 맞춘 샘플 PDF를 docs/references/sample_report_card.pdf로 만들어 실제 업로드로 끝까지 확인
- 바뀐 파일: backend/.../grade/service/GradePdfParsingService.java(GROUP_LABEL 추가), backend/src/test/.../grade/service/GradePdfParsingServiceTest.java(stripsLeadingSubjectGroupLabel 추가), docs/references/sample_report_card.pdf(신규, 로컬 전용·커밋 안 됨), docs/WORKLOG.md
- 확인 결과:
  - 단위 테스트 5개 통과(새 1개), ./gradlew build 통과
  - 실제 백엔드로 docs/references/sample_report_card.pdf(1학년 1·2학기, "교과 과목 단위수 원점수/평균(편차) 성취도(수강자수) 석차등급" 형태 6줄) 업로드 → 6건 전부 인식(실패 0), "국어 공통국어1 4 90/75.5(10.2) A(300) 2" 같은 교과-접두 줄도 과목명을 "공통국어1"로 정확히 인식, credit에 있는 5과목은 반영(appliedToCredit=true), DB에 없는 "진로영어"는 NOT_FOUND로 정확히 미반영. 확인 후 만든 레코드와 건드린 credit_assessment(과목 1·2·3·4·11)는 database/migrations/V4의 원래 시딩 값으로 전부 복원, 성취율도 작업 전 값과 일치 확인
  - 확인 못 함: 실제 나이스에서 내려받은 PDF 원본은 여전히 구하지 못해, 진짜 파일의 줄바꿈·공백·칸 구분이 이 샘플과 같은지는 확인 못 함(교과명 whitelist도 2015/2022 개정 보통교과 기준 추정치)
- 결정과 이유: 교과명 whitelist 방식을 택함(정규식으로 정확한 칸 구분을 모르는 상태에서 안전하게 보통교과 이름만 걷어내는 보수적인 방법). 전문교과·수강자수 13명 이하의 '·' 표기 등은 이번에 다루지 않음
- 막힌 점: 없음
- 다음 할 일: 실제 나이스 PDF 원본 확보 시 샘플/파싱 규칙 재검증

### 2026-11-26 — 성적 관리: PDF 업로드와 직접 입력
- 한 일: 성적 관리(빈 페이지였음)에 처음 기능 구현. DB V10(grade_upload, grade_record: 원점수·과목평균·표준편차·등급 1~9, (student_id, grade_year, term, subject_name) 유니크). 백엔드 새 도메인 패키지 grade: POST /uploads(나이스 성적표 PDF, PDFBox로 텍스트 추출 후 "N학년 N학기" 머리글 + "과목명 원점수/평균(표준편차) 등급" 줄 정규식 파싱, 파일은 파싱 후 버리고 메타만 저장), GET /records?gradeYear=&term=, POST·PUT·DELETE /records(직접 입력·수정·삭제). credit 모듈 반영(사용자 확정): 저장마다 studentId+gradeYear+term+과목명으로 credit_student_course를 찾아, 매칭되면 그 과목의 기존 credit_assessment 전체를 score=round(rawScore/100×maxScore)로 다시 씀(가중치·만점·날짜는 그대로, 결과 성취율이 원점수와 같아짐). 매칭 실패(NOT_FOUND)·모호(AMBIGUOUS)·반영할 평가 없음(NO_ASSESSMENT)은 반영 안 하고 이유를 저장. credit 패키지 파일은 안 건드리고 리포지토리만 주입받아 씀(모듈 분리 유지). 프론트 modules/grades: PDF 업로드 패널(인식/실패/반영 건수, 미반영 이유 목록), 학기 탭(자체 구현, credit과 공유 안 함), 성적 표(반영 배지, 수정·삭제), 직접 입력 모달. frontend/src/api/client.ts에 apiUpload(FormData) 헬퍼 추가. docs/api-contract.md 9장 추가
- 바뀐 파일: database/migrations/V10__create_grade_record.sql, backend/build.gradle.kts(pdfbox), application.yml(multipart 설정), common/exception/GlobalExceptionHandler(MaxUploadSizeExceededException), backend/.../grade/**(entity 2, repository 2, service 5, controller 1, dto 3) 신규, backend/src/test/.../grade/service/GradePdfParsingServiceTest.java 신규, frontend/src/api/client.ts(apiUpload), frontend/src/modules/grades/**(GradesPage 교체, api·types·labels·domain·components 신규), docs/api-contract.md, docs/PROGRESS.md, docs/WORKLOG.md
- 확인 결과:
  - 백엔드 ./gradlew build 통과(PDF 파싱 테스트 4개 포함, 한글 폰트 임베딩이 테스트 환경에서 안 돼 정규식 파싱(parseText)과 PDFBox 추출 경로(ASCII 스모크 테스트)를 분리해 검증). 프론트 npm run build·lint·test(81개) 통과
  - 실제 백엔드(8080, 기존 데모 DB): 직접 추가(공통국어1, 원점수90) → credit_assessment 3건 모두 score=90으로 덮어써짐·성취율 81.4→90.0 확인. 수정(70으로)도 다시 반영됨. 없는 과목명 → NOT_FOUND로 미반영. 등급 20·원점수 200 같은 잘못된 값 → 400 fieldErrors. 실제 한글 PDF(Arial Unicode 폰트로 생성, "1학년 2학기 / 공통수학1 95/66.7(8.0) A(300) 1") 업로드 → 과목명·원점수·평균·표준편차·등급 정확히 인식(해당 학기엔 그 이름의 등록 과목이 없어 NOT_FOUND, 매칭 로직 자체는 확인). 확인 후 만든 레코드(id 1~3)와 건드린 credit_assessment(과목 1) 점수를 전부 원래 값(82/76/85, 성취율 81.4)으로 되돌림
  - 확인 못 함: 실제 나이스 성적표 PDF 샘플이 없어 그 형식으로는 검증 못 함(텍스트 PDF/줄 패턴 가정). 브라우저 확장(claude-in-chrome) 미연결로 화면에서 직접 눌러 확인 못 함(기존과 같은 제약)
- 결정과 이유: 원점수 하나를 지필/수행 여러 평가에 비례 배분해 덮어쓰는 방식을 택함 — 가중치 구조를 안 건드리면서 성취율을 성적표 값과 일치시킬 수 있음(사용자가 "덮어씀"으로 결정, 비례 배분은 내 설계). 매칭된 과목에 평가가 없으면 반영 안 함 — 학생도 모르게 가중치 100% 평가를 새로 만들지 않기 위함. 레코드 수정·삭제 시 credit 점수를 되돌리는 로직은 넣지 않음(범위 밖, 미정)
- 막힌 점: PDFBox 한글 폰트 임베딩 테스트(AppleGothic·AppleMyungjo는 os2 테이블 없음, NotoSansGothic은 한글 글리프 없음, AppleSDGothicNeo.ttc는 컬렉션이라 직접 못 읽음) → PDF 텍스트 추출과 정규식 파싱을 분리해 우회(실제 curl 테스트는 Arial Unicode.ttf로 성공)
- 다음 할 일: 실제 나이스 PDF 샘플로 파싱 규칙 검증, 레코드 매칭 실패 시 과목을 수동으로 지정해 재반영하는 기능 검토, 커밋

### 2026-11-22 — 세특 방향 추천
- 한 일: 세특 초안 화면에 "방향 추천받기". 백엔드 POST /drafts/{id}/guidelines(초안 있음), POST /api/student/record/guidelines(초안 없는 카드, DB에 안 만듦), PUT /drafts/{id}/guideline(채택 저장, 4칸은 안 바꿈). 입력은 희망 학과·목표 대학·과목명·희망 학과 로드맵에서의 지정(핵심/권장, 지정 대학 수). Claude API(Java SDK com.anthropic:anthropic-java 3.3.0, 모델 기본 claude-opus-5-5) + 구조화 출력(JSON 스키마)으로 3안 {title, reason, examples, points}, 프롬프트에 완성 세특 문장 금지 명시. 키는 환경변수 ANTHROPIC_API_KEY로만, 모델·제한 시간·최대 토큰은 record.guideline.ai.*(RECORD_AI_*). 키 없음·호출 실패·응답 모양 이상이면 로드맵 기반 고정 안내 3안. 프론트: 추천 3안 카드와 "이 방향으로 채택"(초안 없는 카드는 채택할 때 POST /drafts로 초안 생성), 4칸 위 접을 수 있는 "채택한 방향" 참고 영역, 4칸 자동 채움 없음, AI 표시 없음. api-contract 8.7~8.10, README·.env.example에 환경변수 이름만
- 바뀐 파일: backend/build.gradle.kts, application.yml, record(controller 2, dto 4, service 5: GuidelineAiClient·ClaudeGuidelineAiClient·FallbackGuidelines·GuidelineContext·RecordGuidelineService, RecordDraft.adoptGuideline), RecordGuidelineServiceTest, frontend records(types, api, labels·test, GuidelinePanel 신규, DraftEditor, Records.module.css), docs/api-contract.md, README.md, .env.example, docs/PROGRESS.md, docs/WORKLOG.md
- 확인 결과:
  - 백엔드 ./gradlew test 95개 통과(새 11개, AI는 가짜 구현으로 대체: AI 3안 통과·입력 내용, 프롬프트 금지 문구, 실패·모양 이상 시 고정 안내, 4안 이상 자르기, 희망 학과 없음, 초안 없는 추천(과목 ID·과목명), 채택 저장·상태 제한, 조사 처리). 프론트 npm test 81개 통과(새 1개), build 통과, lint 경고 0개
  - 실제 백엔드(8081, 일부러 틀린 키): SDK가 실제로 요청을 보내 401 → 고정 안내 3안(FALLBACK)으로 응답. 소프트웨어학과·확률과 통계 → "조사 대학 6곳 중 5곳이 확률과 통계를 핵심 과목으로" 확인. headless Edge 17개 통과: 초안 없는 음악 카드에서 추천(로딩 → 3안, 각 예시·포인트 2~3개, "AI" 글자 없음, 추천만으로는 초안 안 생김) → 채택 시 초안 생성·참고 영역·4칸 빈 칸 그대로 → 접기 → 다시 추천·채택(PUT) → 4칸 저장해도 방향 유지 → 제출 뒤 참고 영역 보임·추천 버튼 없음·채택 PUT 400. 기존 공통국어2 초안 그대로. 내가 만든 행(id 10)만 지움
  - 확인 못 함: 실제 Claude 응답(키 없음) — 완성 문장을 쓰지 않는지, 구조화 출력이 실제로 3안 모양으로 오는지, 응답 시간. 8080 기존 백엔드는 재시작 필요
- 결정과 이유: 초안 없는 카드용 추천은 별도 경로(POST /api/student/record/guidelines)로 두고 채택 때 기존 POST /drafts로 초안 생성(빈 초안이 쌓이지 않게). 거절(refusal) 등 모든 실패는 다른 모델로 넘기지 않고 고정 안내로 대체(항상 응답). 고정 안내의 조사(을/를, 과/와)는 받침으로 고름
- 막힌 점: 셸에서 한글 요청 본문이 깨져 400 → 파이썬으로 UTF-8 파일을 만들어 보냄(서버 문제 아님)
- 다음 할 일: 실제 키로 응답 품질 확인, 선생님 화면, 커밋

### 2026-11-22 — 세특 제출 취소
- 한 일: 참고용 프로그램이라 제출한 뒤에도 학생이 고칠 수 있게 "제출 취소" 추가. POST /api/student/record/drafts/{id}/withdraw: SUBMITTED일 때만 DRAFT로 되돌리고 submitted_at을 비움, 그 밖의 상태(DRAFT·REVISION_REQUESTED·CONFIRMED, 과거 기록 포함)는 400 "제출한 세특만 제출을 취소할 수 있습니다."(fieldErrors 빈 객체). CONFIRMED·PAST는 계속 저장·제출·취소 불가. 화면: 제출 상태의 읽기 전용 화면에 "제출 취소" 버튼, 2단계 확인("제출을 취소할까요? [제출 취소] [닫기]"), 취소하면 "작성 중"으로 다시 편집. 제출 확인 문구를 "제출한 뒤에도 "제출 취소"로 다시 고칠 수 있어요. 제출할까요?"로 바꿈. api-contract.md 8장에 상태 전이 표와 8.6 추가(마커 없음)
- 바뀐 파일: backend record(RecordDraft.withdraw, RecordDraftService.withdraw, RecordDraftController, RecordDraftServiceTest), frontend/src/modules/records/(api.ts, DraftEditor.tsx, labels.ts canWithdraw, labels.test.ts), docs/api-contract.md, docs/PROGRESS.md, docs/WORKLOG.md
- 확인 결과:
  - 백엔드 ./gradlew test 84개 통과(새 3개). 프론트 npm run build 통과, npm run lint 경고 0개, npm test 10개 파일 80개 통과(새 1개). 단 npm test는 중간에 4번 연속 모든 파일이 "Cannot read properties of undefined (reading 'config')"로 실패(테스트 0개 실행) → 코드·설정 변경 없이 다시 돌리니 통과. 원인은 못 찾음(같은 시각 다른 사람이 npm run dev를 다시 띄움)
  - 실제 백엔드: 8080·5173은 다른 사람 프로세스라 건드리지 않고 8081 백엔드 + 임시 vite 설정(5174, 확인 후 삭제)으로 확인. DB에 이미 있던 공통국어2 초안(id 7, SUBMITTED)은 건드리지 않고 음악·확인용 과거 기록으로 확인. headless Edge 16개 통과: 새 제출 확인 문구, 제출 → 읽기 전용 + "제출 취소" 버튼, 2단계 확인(닫기 → 그대로 / 제출 취소 → 작성 중, 4칸 편집, 안내 문구), API DRAFT·submittedAt null·내용 유지, 다시 고쳐 저장·제출, API로 작성 중 withdraw 400·없는 id 404, 과거 기록 withdraw·PUT 400·화면에 버튼 없음, 공통국어2 초안 그대로
  - 확인 후 내가 만든 행(id 8, 9)만 지움. 8081·5174 종료
  - 확인 못 함: 8080 기존 백엔드로는 확인 못 함(재시작 필요), REVISION_REQUESTED 상태에서 화면에 "제출 취소"가 안 보이는 것(단위 테스트·canWithdraw로만 확인)
- 결정과 이유: 제출 취소해도 선생님 코멘트는 지우지 않음(다시 고칠 때 참고). 오류 형식은 기존대로 400
- 막힌 점: npm test 일시 실패(위)
- 다음 할 일: 선생님 화면과 확인 API, 커밋

### 2026-11-22 — 생기부 세특 초안 작성·제출
- 한 일: DB V9 record_draft(학생·학기·과목명 유니크, course_id → credit_student_course ON DELETE SET NULL, source NEW/PAST, status 4종, PAST는 CHECK로 CONFIRMED만). 백엔드 새 도메인 패키지 record: GET /api/student/record/drafts?semester=(등록 과목 중 초안 없는 것은 NONE 카드, 창체 제외, 과거 기록은 뒤에), GET·PUT /drafts/{id}(DRAFT·REVISION_REQUESTED만 저장), POST /drafts(NEW→DRAFT, PAST→CONFIRMED, 중복 400), POST /drafts/{id}/submit(4칸 모두 비면 400). 프론트 modules/records: 학기 탭(?semester=), 세특 카드(초안 없음·작성 중·제출·확인 완료·수정 요청·기존 기록), 4칸 화면(진로 연결이 비면 희망 학과 이름 기본값, 저장·제출, 제출은 브라우저 confirm 대신 2단계 확인, 제출 뒤 읽기 전용, 선생님 코멘트 표시), 과거 기록 추가 창. 상단 역할 전환(src/role, 학생/선생님)과 선생님 모드의 빈 TeacherRecordPage("준비 중"). api-contract.md 8장(contract 마커 없음)
- 바뀐 파일: database/migrations/V9__create_record_draft.sql, backend/.../record/**(11개), backend/src/test/.../record/service/RecordDraftServiceTest.java, frontend/src/role/**(신규), frontend/src/modules/records/**(RecordsPage 교체, 나머지 신규), frontend/src/layout/AppLayout.tsx·.module.css, docs/api-contract.md, docs/PROGRESS.md, docs/WORKLOG.md
- 확인 결과:
  - 백엔드 ./gradlew test 81개 통과(새 14개). 프론트 npm test 10개 파일 79개 통과(새 5개), npm run build 통과, npm run lint 경고 0개
  - 실제 백엔드: 8080·5173은 다른 프로세스(22:55 시작)가 쓰고 있어 건드리지 않고, 8081 백엔드(+V9 적용) + 8081을 가리키는 임시 vite 설정(5174, 확인 후 삭제)으로 확인. curl: 목록 1-2 → 9과목 NONE(창체 제외), semester=4-1 → 400, 없는 id → 404
  - headless Edge(1440px) 27개 통과: 목록·탭·역할 토글 → 통합과학2 4칸(진로 연결 기본값 "소프트웨어학과") 저장 → API DRAFT·courseId 16 → 빈 칸 제출 거부(화면·API 400) → 제출 확인 취소/제출 → 읽기 전용, 제출 뒤 PUT 400 → 과거 기록(1-1 독서) 추가 → 기존 기록·읽기 전용, 중복 추가 오류 → 선생님 모드 "준비 중", 학점 현황은 그대로 → 새로고침 후 유지. 첫 실행에서 4개 실패: 처음 저장 때 "저장했어요." 안내가 사라지는 실제 버그(폼을 다시 그리며 상태가 초기화) → 안내 상태를 상위로 올려 수정. 나머지는 확인 스크립트 문제(목록을 다시 불러오기 전에 확인, Node에서 location 사용)
  - 선생님 코멘트: 작성 API가 없어 DB에서 통합과학2를 REVISION_REQUESTED + 코멘트로 바꾼 뒤 5개 확인(수정 요청 배지, 코멘트 표시, 다시 편집·저장·제출, 제출 뒤에도 코멘트 유지)
  - 확인 후 테스트로 만든 record_draft 행을 모두 지움(0행). 희망 학과(소프트웨어학과)는 건드리지 않음. 8081·5174 종료
  - 확인 못 함: 8080 기존 백엔드로는 확인 못 함(재시작 필요), 좁은 화면 배치, 4칸이 아주 길 때
- 결정과 이유: semester는 '학년-학기' 문자열. 창체는 과목 세특이 아니라 카드에서 뺌. 수정 불가·빈 제출은 기존 오류 형식에 맞춰 400(409 같은 새 형식을 만들지 않음). 초안 없는 카드는 열기만 해서는 만들지 않고 처음 저장할 때 POST(빈 초안이 쌓이지 않게). 역할은 데모용이라 저장하지 않음(새로고침하면 학생)
- 막힌 점: 위 8080 포트 사용 중, 처음 저장 안내 버그
- 다음 할 일: 선생님 화면(TeacherRecordPage)과 확인 API, 커밋

### 2026-11-22 — 희망 학과 저장 기능
- 한 일: 학생부 관리 공통 "희망 학과"(학생당 1개, 목표 대학은 선택). DB V8 student_goal(student_id VARCHAR(100) 유니크, department_id → credit_department FK, target_university NULL 허용, updated_at). 백엔드 새 도메인 패키지 goal(controller/service/entity/repository/dto): GET /api/student/goal(없으면 JSON null), PUT /api/student/goal(저장·변경, 학과 없으면 404, departmentId 비면·목표 대학 100자 초과면 400). 프론트 src/goal/: GoalProvider(한 번 불러와 4개 탭에 컨텍스트 제공), 상단 칩("희망 학과: ○○ · 목표 대학: △△ ✎" / "희망 학과 설정"), 설정 창(기존 /departments?query= 검색 + 목표 대학 입력). 학과 로드맵: 검색 전에는 희망 학과 자동 조회, 다른 학과 검색은 미리보기 + "희망 학과로 설정"(목표 대학 유지). 학점 현황: 희망 학과가 없으면 "학과 로드맵에서 희망 학과를 찾아보세요" 안내. api-contract.md 7장 추가(contract 마커 없음)
- 바뀐 파일: database/migrations/V8__create_student_goal.sql, backend/src/main/java/com/learnershigh/goal/**(5개), backend/src/test/java/com/learnershigh/goal/**(서비스 7개·컨트롤러 3개 테스트), frontend/src/goal/**(신규), frontend/src/layout/AppLayout.tsx·.module.css, frontend/src/modules/credit/CreditPage.tsx·.module.css, frontend/src/modules/credit/roadmap/DepartmentRoadmapPage.tsx·.module.css, docs/api-contract.md, docs/PROGRESS.md, docs/WORKLOG.md. 수행평가·생기부 관리·성적 관리 탭 파일은 안 건드림
- 확인 결과:
  - 백엔드 ./gradlew test 67개 통과(새 10개). 처음에 GET이 null이면 Spring이 빈 본문을 보내 컨트롤러 테스트가 실패 → NullNode로 JSON null을 쓰도록 고쳐 통과
  - 프론트 npm test 9개 파일 74개 통과(새 3개: 칩 문구), npm run build 통과, npm run lint 경고 0개
  - 실제 백엔드: 8080은 이미 다른 java 프로세스(PID 31996, 이번 코드 반영 전 클래스)가 쓰고 있어 내 bootRun은 포트 충돌로 실패(직전에 Flyway가 로컬 DB를 V8까지 적용함). 그 프로세스는 건드리지 않고 8081로 띄우고, 8081을 가리키는 임시 vite 설정(확인 후 삭제)으로 5174에서 확인. curl: 처음 GET → 200 null, PUT 9999 → 404, PUT 빈 학과 → 400
  - headless Edge(1440px) 25개 항목 통과: 칩 "희망 학과 설정"·학점 현황 안내 → 칩으로 간호학과+서울대학교 저장 → 칩 문구, 로드맵 자동 조회와 "희망 학과" 표시 → 컴퓨터공학과 미리보기(저장 안 됨 확인) → "희망 학과로 설정"(목표 대학 유지) → 학점 현황 안내 사라짐, 수행평가·생기부·성적 탭에서도 같은 칩 → 새로고침 후 유지 → 목표 대학 비우고 저장
  - 확인 후 테스트로 저장한 student_goal 행을 지워 처음 상태(저장된 값 없음)로 되돌림. 8081·5174 서버 종료
  - 확인 못 함: 8080에 떠 있는 기존 백엔드로는 확인 못 함(재시작해야 /api/student/goal이 생김), 목표 대학 100자 초과 400은 단위 테스트로만 확인, 좁은 화면 배치
- 결정과 이유: 학점 모듈 밖의 공통 기능이라 백엔드 패키지 goal, 프론트 src/goal로 분리(테이블도 요청대로 student_goal, credit_ 접두사 없음). 로드맵 자동 조회는 상태를 effect로 바꾸지 않고 "검색창을 건드리기 전이면 희망 학과"로 계산
- 막힌 점: 위 8080 포트 충돌
- 다음 할 일: 8080 백엔드 재시작 후 화면 확인, 커밋

### 2026-11-12 — 학과 로드맵 점검 요약 한 줄 추가
- 한 일: 학과 로드맵 화면의 학과 이름·기준 문구 아래, "전체 대학 공통 과목" 카드 위에 "다수 대학 공통 과목 N개 중 M개 등록" 한 줄 추가. N = 전체 대학 공통 과목 + 다수 대학 공통 과목(50% 이상) 수, M = 그중 강조 표시되는(이미 등록한) 과목 수. N이 0이면 숨김. 과목 분류(전체 공통/다수 공통/대학별 다름)와 강조 판단(isHighlighted = alreadyRegistered)을 roadmap/subjectGroups.ts 순수 함수로 옮겨 화면의 섹션 분류, 과목 행 강조, 요약이 같은 함수를 쓰게 함. frontend만 수정(DB·API 그대로)
- 바뀐 파일: frontend/src/modules/credit/roadmap/(subjectGroups.ts·subjectGroups.test.ts 신규, DepartmentRoadmapPage.tsx, DepartmentRoadmapPage.module.css), docs/PROGRESS.md, docs/WORKLOG.md
- 확인 결과: npm test 8개 파일 71개 통과(새 테스트 3개: 50% 이상만 세고 49.9%는 제외, 전체 대학 공통 과목 포함, N이 0인 경우), npm run build 통과, npm run lint 경고 0개. 확인 못 함: 브라우저 화면(백엔드를 띄워 학과를 골라 요약 줄이 보이는지, 등록 후 숫자가 바뀌는지는 보지 않음)
- 결정과 이유: 문구는 요청대로 "다수 대학 공통 과목"으로 두되 전체 대학 공통 과목도 숫자에 포함. 숫자 강조는 기존 변수(--color-text, --color-accent)만 씀. 50% 기준은 MAJORITY_RATIO_PERCENT 상수 하나로 둠(기존 화면의 50과 같은 값)
- 막힌 점: 없음
- 다음 할 일: 브라우저에서 요약 줄 확인

### 2026-11-12 — 학점 현황 좌우 배치 변경
- 한 일: 학점 현황 화면의 두 컬럼을 맞바꿈(왼쪽: 경고 배너·학기 탭·과목 표, 오른쪽: 졸업 기준 진행 카드·남은 필수 이수 과목). CSS grid의 grid-column/grid-row로 위치만 바꾸고 DOM 순서와 TSX·로직·API는 그대로 둠. 960px 이하에서는 위치 지정을 풀어 DOM 순서(졸업 기준 카드 → 필수 과목 → 과목 표)로 쌓음. PRD 10장에 목업과 좌우가 다르다는 내용 추가. main에서 브랜치 layout-swap을 만들어 작업(커밋·push 안 함, demo-ok 태그는 로컬에 없어 건드리지 않음)
- 바뀐 파일: frontend/src/modules/credit/CreditPage.module.css, docs/PRD.md(10장), docs/PROGRESS.md(최종 갱신, 완료 한 줄), docs/WORKLOG.md
- 확인 결과:
  - npm test 7개 파일 68개 통과, npm run build 통과, npm run lint 경고 0개
  - MySQL(Docker) + 백엔드 bootRun + npm run dev를 띄우고 headless Edge(CDP)로 /credit을 열어 패널 위치를 재고 스크린샷을 봄. 1920px: 과목 표 패널 left 257·너비 826, 졸업 기준 카드와 필수 과목 left 1098·너비 550(3:2), 가로 스크롤 없음. 800px·390px: 한 줄, 위에서부터 졸업 기준 카드 → 필수 과목 → 과목 표, 페이지 가로 스크롤 없음
  - 확인 못 함: 실제 기기(모바일), 960px 경계 바로 위·아래 너비, 키보드 탭 이동 순서(DOM 순서가 졸업 기준 쪽이 먼저라 넓은 화면에서는 눈에 보이는 순서(과목 표가 왼쪽)와 탭 순서가 다를 수 있음)
- 결정과 이유: "너비 비율 유지"는 각 영역이 원래 너비를 그대로 갖는 것으로 해석해 grid-template-columns를 3fr minmax(320px, 2fr)로 둠(과목 표 3, 졸업 기준 쪽 2, 최소 320px). 좁은 화면 순서를 위해 DOM은 바꾸지 않고 CSS 위치 지정만 씀
- 막힌 점: 학점 현황 API가 forceReal이라 mock만으로는 화면이 안 떠서 백엔드를 띄워 확인함. 확인 때 DB 숫자가 시연 초기값과 달랐음(이수 완료 35, 수강 중 33) — 데이터는 건드리지 않음
- 다음 할 일: 화면을 보고 승인되면 layout-swap 브랜치 커밋. 390px에서 페이지 제목·버튼 줄이 여러 줄로 꺾이고 과목 표가 패널 안에서 가로 스크롤되는 것은 이번 변경 전부터 있던 모양이라 손대지 않음

### 2026-11-10 — 학과 로드맵: DB·API·프론트 연결 (1차 구현)
- 한 일:
  1) 설계 과정: docs/dept_subject_2depth.xlsx(대교협 2028학년도 권역별 대학별 권장과목, 학과카드·1depth_공통과목·2depth_학교별·참고_교육청예시 시트 사용) 구조 분석 → 화면 와이어프레임(Artifact) → 확장성 검토 → 테이블 설계, 사용자와 단계별로 확인하며 진행. 선이수 조건(부산교육청 근거 미확인 자료)은 저장하지 않기로 함
  2) DB(V6): credit_department(학과, effective_year로 연도별 재시딩 가능), credit_department_subject(추천 과목, ratio_percent로 전체공통/다수공통/학교별다름 구분, catalog_id FK로 기존 과목 카탈로그와 연결 — 89개 과목명이 전부 기존 291개 카탈로그와 정확히 일치해 텍스트 대신 FK로 연결함)
  3) DB(V7): 엑셀을 파이썬으로 읽어 INSERT문 생성(학과 92개 + 추천 행 2035개, 대학명은 콤마 텍스트). catalog_id/department_id는 이름으로 서브쿼리 조회(V4 seed와 같은 방식)
  4) 백엔드: Department·DepartmentSubject 엔티티(읽기 전용, 변경 메서드 없음), DepartmentRepository(findByEffectiveYear, 최신 연도 조회)·DepartmentSubjectRepository, DepartmentService(검색은 CourseCatalogService.search와 같은 방식 — 전체 조회 후 공백무시 부분일치+limit 10, 상세는 과목을 비율 내림차순으로 모아 데모 학생의 기존 등록 과목과 catalogId를 대조해 alreadyRegistered 계산), DepartmentController(GET /departments?query=, GET /departments/{id})
  5) 프론트: /credit/roadmap 라우트, CreditPage 헤더에 보조 버튼("학과 로드맵", 나침반 아이콘, 신규 과목 등록 버튼보다 왼쪽에 둠) 추가. DepartmentRoadmapPage: 검색(자동완성, CourseRegisterModal의 catalog 검색과 같은 패턴) → 선택 → 전체 대학 공통/다수 대학 공통/대학별로 다른 과목 3단 표시, "대학별로 다른 과목"은 기본 접힌 토글, 각 과목에 "요구 대학 보기" 2차 토글, 이미 등록한 과목은 테두리·막대 색 강조. "참고: 시도교육청 예시" 섹션은 TODO 주석과 함께 유지(아래 결정과 이유 참고)
- 바뀐 파일: database/migrations/V6__create_department_tables.sql·V7__seed_department_roadmap.sql(신규), backend/.../entity/{Department,DepartmentSubject}.java, repository/{DepartmentRepository,DepartmentSubjectRepository}.java, dto/{DepartmentSummaryResponse,DepartmentSubjectResponse,DepartmentDetailResponse}.java, service/DepartmentService.java, controller/DepartmentController.java(전부 신규), backend/src/test/.../DepartmentServiceTest.java(신규), frontend/src/router.tsx(라우트 추가), layout/icons.tsx(CompassIcon), layout/PageHeader.module.css(.actions를 flex로, 버튼 여러 개 지원), modules/credit/CreditPage.tsx·CreditPage.module.css(보조 버튼), modules/credit/roadmap/(DepartmentRoadmapPage.tsx·module.css, api.ts, types.ts 전부 신규)
- 확인 결과(확인하지 못한 것 포함):
  - 백엔드 단위 테스트 6개 추가(DepartmentServiceTest), `./gradlew build` 전체 통과. 또 UnfinishedStubbingException(when().thenReturn() 안에서 mock을 새로 만드는 것)을 겪어서 변수로 분리해 해결 — 이번이 세 번째라, 다음에 Mockito 테스트 작성 시 처음부터 변수로 뺄 것
  - 실제 서버에 Flyway로 V6·V7 적용 후 DB 직접 조회로 확인: credit_department 92행, credit_department_subject 2035행, 간호학과 데이터(생명과학 76.9%, 화학 53.8% 등 14개 과목)가 엑셀 원본과 1:1 일치, full_common 플래그도 ratio=100 행에서 정상 동작(고고학과 '한문' 등)
  - curl로 GET /departments?query=간호 → 간호학과 1건, GET /departments/{id} → 과목 14개가 비율 내림차순으로, "확률과 통계"(데모 학생이 실제 등록한 과목)만 alreadyRegistered:true로 정확히 계산됨을 확인
  - frontend `npm run build`·`npm test`(68개) 통과, Vite 개발 서버(5173) 프록시로도 같은 응답 확인(HMR 로그에 에러 없음)
  - 확인 못 함: 브라우저 확장이 연결되지 않아 화면에서 직접 검색 → 선택 → 토글을 눌러보는 것(이전 WORKLOG들과 같은 제약)
- 결정과 이유:
  - "참고: 시도교육청 예시"(서울시교육청교육연구정보원 자료)는 원본에 "무단전재·게시 금지, 교사의 학생 지도 목적만 예외" 조건이 있어 실제 배포 전 이용 승인이 필요하다고 사용자에게 안내함. 사용자가 "실사용 서비스 개발에 바로 들어가는 게 아니니 지금은 쓰고 나중에 팀원에게 고지"하기로 해서, DB에는 시딩하고 화면에도 노출해 두되 코드에 TODO 주석("승인 전까지 배포 빌드에서는 뺀다")을 남김. docs/PROGRESS.md "미정"에도 적어 둠
  - 요구 대학 목록은 정규화된 대학 테이블 대신 콤마 텍스트 컬럼으로 저장 — "요구 대학 보기" 토글 표시 용도뿐이라 과설계라고 판단
  - effective_year 컬럼을 넣어 연도별 자료 추가를 염두에 뒀지만, 상세 조회(GET /departments/{id})는 PK인 id로만 조회하면 되고(그 행 자체가 이미 특정 연도), 검색(GET /departments?query=)만 "가장 최근 effective_year"로 필터링하면 되게 설계함
  - 3단 분류(전체공통/다수공통/학교별다름)는 백엔드가 분류해서 내려주지 않고, ratio_percent·fullCommon 필드만 주고 frontend가 분류함 — 분류 기준이 화면 표시 방식과 강하게 묶여 있어서 백엔드에 넣으면 오히려 화면 바뀔 때마다 API도 바뀌어야 함
- 막힌 점: 없음
- 다음 할 일: 브라우저에서 검색→선택→토글 직접 확인(확장 연결되면), 서울시교육청교육연구정보원 승인 여부 확인

### 2026-11-10 — "참고용 예측" 안내 문구 삭제 (CLAUDE.md 규칙 변경)
- 한 일: 화면의 이수 위험 표시마다 붙어 있던 "참고용 예측이며 학교의 공식 판정이 아닙니다" 문구를 전부 지움. 사용자가 "교육청 자료 기반으로 데이터를 넣었는데 이런 문구가 있으면 곤란하다"며 요청. 이 문구는 CLAUDE.md에 "화면에 반드시 표시한다"고 명시돼 있던 규칙이라, 그냥 화면만 지우면 문서와 안 맞아서 먼저 사용자에게 확인하고 CLAUDE.md 규칙 자체도 같이 지우기로 함(사용자가 "CLAUDE.md 규칙도 같이 바꾸고 전부 삭제" 선택)
- 바뀐 파일: frontend/src/modules/credit/components/Disclaimer.tsx·Disclaimer.module.css(삭제), labels.ts(DISCLAIMER 상수 삭제), CreditPage.tsx·components/{RequiredCourseList,RiskAlertBanner,AssessmentDrawer}.tsx(Disclaimer import·호출 제거, AssessmentDrawer의 다 안 쓰는 `warned` 변수도 같이 제거), CLAUDE.md(목표 문단에서 해당 문장 삭제), docs/PRD.md(1장·5장·14장의 같은 문구 3곳 삭제, CLAUDE.md와 안 맞게 두지 않으려고 같이 고침)
- 확인 결과(확인하지 못한 것 포함):
  - `npm test`(68개) 전부 통과, `npm run build`(tsc + vite) 통과 — 모듈 수가 71→69로 줄어든 것으로 Disclaimer 컴포넌트·CSS가 빠졌음을 확인
  - grep으로 frontend/src, backend, docs, CLAUDE.md 전체에 "참고용 예측"·"공식 판정"·"Disclaimer" 문자열이 더 없는지 확인(WORKLOG의 과거 날짜 항목에는 그대로 남겨둠 — 기존 항목은 고치지 않는다는 규칙)
  - 화면에서 실제로 문구가 사라졌는지는 브라우저 확장이 연결되지 않아 직접 보지 못함(빌드·테스트로만 확인)
- 결정과 이유: 이 문구는 CLAUDE.md의 명시적 요구사항이라 코드만 지우면 문서-구현 불일치가 생긴다고 판단해 사용자에게 먼저 확인을 받음. 사용자가 명확히 CLAUDE.md도 같이 바꾸라고 선택해서 진행
- 막힌 점: 없음
- 다음 할 일: 없음 (이번 요청은 완료)

### 2026-11-10 — 과목 삭제 500 오류 수정(파생 삭제 쿼리에 트랜잭션 없음)
- 한 일: 사용자가 화면에서 과목 삭제를 눌렀을 때 오류가 난다고 알려줘서 원인 확인. 평가가 있는 과목을 DELETE하면 500이 나는 버그를 고침. CourseManagementService.delete()에 @Transactional 추가
- 바뀐 파일: backend/src/main/java/com/learnershigh/credit/service/CourseManagementService.java
- 확인 결과(확인하지 못한 것 포함):
  - /tmp/backend-bootrun.log에서 원인 확인: `jakarta.persistence.TransactionRequiredException: No EntityManager with actual transaction available for current thread - cannot reliably process 'remove' call` at `AssessmentRepository.deleteByStudentCourseId`. Spring Data JPA의 파생 삭제 쿼리(deleteBy...)는 CrudRepository의 save/delete와 달리 자동으로 트랜잭션에 들어가지 않아서, 평가가 1건 이상 있는 과목을 지울 때만 터짐(평가가 없으면 지울 게 없어서 안 터짐) — 그래서 어제 curl 테스트 때는 평가 없는 새 과목으로만 삭제를 확인해서 못 잡았음
  - 백엔드 재기동 후 평가가 있는 새 과목(등록 → 평가 추가 → 삭제)으로 재현·수정 확인: DELETE 204, 평가·과목 모두 삭제됨(재조회 404). 기존 단위 테스트(CourseManagementServiceTest)는 리포지토리를 mock으로 띄워 트랜잭션 레이어를 안 타서 이 버그를 못 잡았음(통합 테스트가 없어서 실제 서버로 재현해야 했음)
  - `./gradlew build` 재통과 확인
- 결정과 이유: 서비스 메서드 하나에만 트랜잭션이 필요해서 클래스 전체가 아니라 delete() 메서드에만 @Transactional을 붙임. changeStatus()는 save() 하나뿐이라(CrudRepository 기본 메서드는 자체로 트랜잭션 처리) 그대로 둠
- 막힌 점: 없음
- 다음 할 일: 평가 추가·수정은 둘 다 단일 save()라 같은 문제는 없어 보이지만, 비슷한 파생 삭제/배치 쿼리를 더 추가할 때는 항상 트랜잭션 필요 여부를 먼저 확인하기

### 2026-11-10 — 과목 상세·상태변경·삭제, 평가 추가·수정·삭제 구현 (남은 API 전부)
- 한 일:
  1) GET /courses/{courseId}(4.6, 과목 상세): CourseDetailService + CourseItemAssembler.toDetail(기존 toItem 재사용, CourseItemResponse를 @JsonUnwrapped로 감싸 CourseDetailResponse 조립, 평가는 id 오름차순)
  2) PATCH /courses/{courseId}(4.7, 이수 상태 변경)·DELETE /courses/{courseId}(4.8, 과목+평가 함께 삭제): CourseManagementService. PATCH는 먼저 과목을 찾고(없으면 404) 그다음 status 값을 검증(계약과 동일한 순서)
  3) POST·PUT·DELETE /courses/{courseId}/assessments(4.9~4.11): AssessmentService. frontend domain/validation.ts(validateAssessment)와 같은 검증(제목 공백, 날짜 형식, 만점>0, 득점 범위, 반영비율>0·합계 한도)을 그대로 포팅. kind가 WRITTEN/PERFORMANCE가 아니면 계약에는 없지만 방어적으로 "평가 종류를 선택하세요." 추가(널/이상값으로 반영비율 한도 계산이 깨지는 것 방지)
  4) 5개 서비스가 공통으로 쓰는 "courseId로 과목 찾기, 없으면 404"를 StudentCourseFinder로 뽑음(courseId가 숫자가 아니거나 다른 학생 과목이면 404)
  5) 엔티티에 변경 메서드 추가: StudentCourse.changeStatus(상태만), Assessment에 생성자(신규 저장용)·update(수정용, taskId는 안 바꿈). 둘 다 기존엔 생성자 없이 protected 기본 생성자뿐이라 추가가 필요했음
  6) frontend modules/credit/api.ts의 나머지 6개(getCourseDetail, changeCourseStatus, deleteCourse, addAssessment, updateAssessment, deleteAssessment)에 forceReal:true 적용 — 이제 전부 실제 백엔드로 보냄
- 바뀐 파일: backend/.../dto/{AssessmentRequest,AssessmentResponse,ChangeCourseStatusRequest,CourseDetailResponse}.java(신규), credit/service/{StudentCourseFinder,CourseDetailService,CourseManagementService,AssessmentService}.java(신규), credit/service/CourseItemAssembler.java(toDetail 추가), credit/entity/{StudentCourse,Assessment}.java(changeStatus·생성자·update 추가), credit/repository/AssessmentRepository.java(findByStudentCourseIdOrderByIdAsc, deleteByStudentCourseId 추가), credit/controller/CreditCourseController.java(6개 엔드포인트 추가), backend/src/test/java/com/learnershigh/credit/service/{StudentCourseFinderTest,CourseDetailServiceTest,CourseManagementServiceTest,AssessmentServiceTest}.java(신규), frontend/src/modules/credit/api.ts(나머지 6개 forceReal)
- 확인 결과(확인하지 못한 것 포함):
  - 백엔드 단위 테스트 23개 추가, `./gradlew build` 전체 통과(10개 테스트 클래스 총 52개). Mockito 문제 두 가지를 또 만남: ① when(...).thenReturn(List.of(existing(...), existing(...))) 처럼 thenReturn 인자 안에서 또 다른 mock을 만드는 중첩 스터빙(UnfinishedStubbingException, 이전 WORKLOG에서도 겪은 것과 같은 종류) → 변수로 분리해서 해결 ② Assessment를 mock(Assessment.class)로 만들 때 getStudentCourseId()를 안 스텁하면 null이 아니라 Mockito 기본값 0L이 나와서(박싱된 숫자 타입은 null 대신 0을 돌려주는 Mockito 기본 동작) ownership 비교가 조용히 실패해 의도한 "같은 과목" 테스트가 틀린 이유로 통과하길 기대했는데 404가 나옴 → getStudentCourseId()를 명시적으로 스텁해서 해결
  - Docker Desktop 기동 → MySQL 헬시 확인 → 백엔드 bootRun → 실제 서버에 curl로 6개 엔드포인트를 전부 직접 호출해 docs/api-contract.md 4.6~4.11 예시와 응답을 대조: GET courses/16(통합과학2) 상세가 문서 예시와 완전히 일치, POST 평가 추가 후 achievementRate 47.85714285714286·riskLevel CAUTION·requiredAverage 없음이 문서 예시와 정확히 일치, 반영비율 한도 초과 오류 메시지("이미 40% 사용, 남은 0%") 일치, PUT 평가 수정 성공, 다른 과목 경로로 PUT하면 404 "평가를 찾을 수 없습니다." 확인, PATCH 상태 변경(COMPLETED↔IN_PROGRESS) 확인, DELETE 평가·DELETE 과목(새로 등록한 임시 과목으로) 성공 후 재삭제 시 404 확인, PATCH 잘못된 상태값 400 확인
  - VITE_USE_MOCK=false로 프론트 개발 서버(5173)까지 띄워 서버가 정상 응답하는 것은 확인했지만, 브라우저 확장(claude-in-chrome)이 연결되지 않아 화면에서 직접 점수 입력·상태 변경·삭제를 눌러보는 것은 확인 못 함(이전 WORKLOG들과 같은 제약)
- 결정과 이유:
  - CourseDetailResponse는 CourseItemResponse를 필드 복제 대신 @JsonUnwrapped로 감싸 재사용함 — requiredAverage의 @JsonInclude(NON_NULL) 처리를 두 곳에 유지보수할 필요가 없게 하려고
  - evaluatedOn 검증은 frontend와 같은 정규식(YYYY-MM-DD)만 쓰고, 정규식을 통과한 뒤 LocalDate.parse가 실패하는 경우(예: 2026-13-40)는 frontend에 없는 경계라서 계약엔 안 적혀 있지만 같은 "날짜를 입력하세요." 오류로 처리함(그대로 두면 500이 나서 서버 입력 경계 보호 차원)
- 막힌 점: 없음
- 다음 할 일: VITE_USE_MOCK=false로 브라우저에서 전체 화면 확인(브라우저 확장 연결되면), api-contract.md의 catalogId 예시 불일치 등 "미정" 항목 정리

### 2026-10-28 — GET /courses, GET /required-courses 구현, 과목 표·필수 과목 패널 실제 API 연결
- 한 일:
  1) GET /api/student/credit/courses?gradeYear=&term= (api-contract.md 4.2): CourseQueryService.getCourses가 그 학년·학기 과목을 등록 순서(id 오름차순)로 가져와 totalCredits(학점 합)와 과목 목록을 돌려줌. 과목이 없으면 courses: [], totalCredits: 0
  2) GET /api/student/credit/required-courses (api-contract.md 4.3): 학생의 전체 과목 중 courseType=COMMON이고 status != COMPLETED인 것만 필터링
  3) 두 API가 공통으로 쓰는 "StudentCourse → CourseItem 변환"을 CourseItemAssembler로 뽑아냄(이름 조회 + CreditCalculationService.evaluate 호출). CourseRegistrationService에 있던 중복된 이름-조회 로직(private resolveName)도 CourseCatalogService.resolveCourseName(공용)으로 옮겨 합침
  4) StudentCourseRepository의 조회 메서드에 OrderByIdAsc를 붙여 등록 순서를 보장(findByStudentIdAndGradeYearAndTermOrderByIdAsc, findByStudentIdOrderByIdAsc) — 이전엔 순서 보장이 없었음(등록 중복 검사·요약 집계는 순서와 무관해 문제없었지만 화면 표시는 순서가 필요해서 이번에 추가)
  5) frontend modules/credit/api.ts의 getCourses·getRequiredCourses에 forceReal:true 적용(요약·catalog·등록과 같은 패턴)
- 바뀐 파일: backend/src/main/java/com/learnershigh/credit/service/{CourseItemAssembler,CourseQueryService}.java(신규), credit/dto/{SemesterCoursesResponse,RequiredCoursesResponse}.java(신규), credit/service/{CourseCatalogService,CourseRegistrationService,CreditSummaryService}.java(수정 — resolveCourseName 공용화, repository 메서드명 변경), credit/repository/StudentCourseRepository.java(OrderByIdAsc), credit/controller/CreditCourseController.java(GET courses·required-courses 추가), backend/src/test/java/com/learnershigh/credit/service/{CourseQueryServiceTest,CourseItemAssemblerTest}.java(신규), CourseRegistrationServiceTest.java·CreditSummaryServiceTest.java(리포지토리 메서드명 변경 반영), frontend/src/modules/credit/api.ts(getCourses·getRequiredCourses forceReal)
- 확인 결과(확인하지 못한 것 포함):
  - 단위 테스트 6개 추가(CourseQueryServiceTest 4개, CourseItemAssemblerTest 1개 — 나머지는 기존 리포지토리 메서드명 변경에 따른 수정), `./gradlew build` 전체 통과(총 32개)
  - 실제 서버로 curl 확인: 사용자가 화면에서 직접 등록한 "확률과 통계"(2학년 1학기, GENERAL, 4학점)가 GET /courses?gradeYear=2&term=1에 정상적으로 나타남(등록은 이전부터 실제 DB에 저장되고 있었는데 조회 API가 없어 화면에 안 보였던 것 — 이번에 그 문제를 해결함). GET /required-courses는 공통과목 중 미이수 8개(성취율·위험단계 포함, RISK인 통합과학2만 requiredAverage 필드 있음)를 정확히 돌려줌
  - Vite 개발 서버(5173) 프록시로도 같은 응답 확인. frontend 단위 테스트(68개) 전부 통과
  - 확인 못 함: 화면(브라우저)에서 실제로 과목 표·필수 과목 패널이 이 값으로 바뀌는 모습 — 브라우저 확장이 연결되지 않아 여전히 못 봄
- 결정과 이유:
  - CourseRegistrationService의 private resolveName을 지우고 CourseCatalogService.resolveCourseName로 합친 이유: 똑같은 "catalogId면 catalog.name, 아니면 customName" 로직이 세 번째로 필요해져서(등록 중복검사, 요약과 무관하지만 이번 조회 두 곳) 중복을 없앰
  - 과목 상세(GET courses/{courseId})·평가 변경 API는 여전히 mock이라, 방금 실제 DB에 생긴 과목을 화면에서 눌러 점수를 입력하려 하면 mock 저장소에 그 id가 없어 오류(404)가 난다 — 다음 작업(PROGRESS.md "다음 할 일" 1번)에서 해결 예정. 지금 사용자에게 바로 알림
- 막힌 점: 없음
- 다음 할 일: GET courses/{courseId}(과목 상세) + 과목 변경 API(PATCH·DELETE) + 평가 API를 실제 백엔드로 구현 — 그래야 방금 생긴 "표에는 보이는데 눌러서 점수 입력하면 오류나는" 간극이 없어짐

### 2026-10-28 — 계산 서비스와 GET /summary 구현, 첫 화면 요약 카드 실제 API 연결
- 한 일:
  1) 계산 서비스(CreditCalculationService): frontend domain/completion.ts(achievementRate, attendanceRate, riskLevel, requiredAverage)를 그대로 포팅. 차이점은 기준값을 COMPLETION_RULES 상수 대신 credit_completion_rule(course_type별 effective_year가 가장 큰 행)에서 읽음(CLAUDE.md "이수 기준은 설정값으로 둔다")
  2) 엔티티·리포지토리 신규 추가: Assessment(credit_assessment), CompletionRule(credit_completion_rule), GraduationRule(credit_graduation_rule) + 각 리포지토리. StudentCourseRepository에 findByStudentId 추가
  3) GET /api/student/credit/summary (api-contract.md 4.1): CreditSummaryService가 학생의 전체 과목을 이수 상태로 나눠 학점을 더하고, 수강 중 과목만 계산 서비스로 평가해 alert(riskCount/cautionCount)를 센다. DTO는 CreditSummaryResponse/CreditProgressResponse/CreditAlertResponse(record)
  4) frontend modules/credit/api.ts의 getSummary()에 forceReal:true 적용 — catalog 검색·과목 등록과 같은 방식으로 VITE_USE_MOCK 값과 관계없이 항상 실제 백엔드를 호출하도록 바꿈(첫 화면 요약 카드가 mock이 아니라 DB 값을 보여주게)
- 바뀐 파일: backend/src/main/java/com/learnershigh/credit/entity/{Assessment,CompletionRule,GraduationRule}.java(신규), credit/repository/{AssessmentRepository,CompletionRuleRepository,GraduationRuleRepository}.java(신규), credit/repository/StudentCourseRepository.java(findByStudentId 추가), credit/service/{CourseEvaluation,CreditCalculationService,CreditSummaryService}.java(신규), credit/dto/{CreditProgressResponse,CreditAlertResponse,CreditSummaryResponse}.java(신규), credit/controller/CreditCourseController.java(GET /summary 추가), backend/src/test/java/com/learnershigh/credit/service/{CreditCalculationServiceTest,CreditSummaryServiceTest}.java(신규), frontend/src/modules/credit/api.ts(getSummary forceReal)
- 확인 결과(확인하지 못한 것 포함):
  - 백엔드 단위 테스트 11개 추가(PRD 6장 테스트 케이스 7개 포함) 전부 통과, `./gradlew build` 전체 통과(기존 CourseRegistrationServiceTest 포함 26개 전부 통과). 처음엔 Mockito strict stubbing 때문에 8개가 실패(UnnecessaryStubbingException 7개 — 시나리오마다 안 쓰는 필드가 있어서 lenient()로 바꿈. UnfinishedStubbingException 1개 — when(...).thenReturn(Optional.of(graduationRule(...))) 처럼 thenReturn 인자 안에서 또 다른 mock의 when()을 부르는 중첩 스터빙 문제라 변수로 빼서 해결, 이전 WORKLOG의 CourseRegistrationServiceTest와 같은 종류의 문제)
  - 실제 서버(Java 21 + MySQL, Flyway V5까지 적용된 상태)로 GET /api/student/credit/summary를 curl로 직접 호출: {"graduationCredits":192,"completedCredits":32,"inProgressCredits":36,"remainingCredits":124,"subjectCredits":{"earned":29,"required":174},"creativeCredits":{"earned":3,"required":18},"alert":{"riskCount":1,"cautionCount":1}} — 내부적으로 32+36+124=192 일치, subjectCredits.earned(29)=completedCredits(32)-creativeCredits.earned(3) 일치 확인
  - Vite 개발 서버(5173)를 통해 같은 엔드포인트(/api/student/credit/summary)를 curl로 호출해 프록시가 백엔드와 같은 값을 돌려주는 것까지 확인. 다만 브라우저 확장(claude-in-chrome)이 연결되어 있지 않아 실제 화면(SummaryCard)이 이 값으로 렌더링되는 모습은 직접 보지 못함(확인 못 함 — curl로 받은 응답 모양은 frontend CreditSummary 타입과 필드가 일치하는 것만 코드로 대조함)
  - 작업 중 포트 8080을 이미 점유하고 있던 이전 백엔드 프로세스(이번 변경 전 빌드로 2시간 넘게 떠 있던 것)를 발견해 종료하고 새로 빌드한 걸로 재기동함
  - GET /courses, GET /required-courses는 이번에 만들지 않아 여전히 mock(VITE_USE_MOCK)으로 동작함. 화면의 "남은 필수 이수 과목", "학기별 수강 과목" 패널과 경고 배너의 과목 목록 부분은 아직 mock 데이터 기준
- 결정과 이유:
  - 완료 과목의 평가는 요약 계산에 쓰지 않아(경고는 수강 중 과목만 센다) AssessmentRepository 조회를 inProgress 과목 id로만 제한함(불필요한 조회 줄임)
  - credit_completion_rule·credit_graduation_rule에 맞는 행이 없으면(데이터 누락) 조용히 기본값을 추측하지 않고 IllegalStateException을 던지도록 함 — CLAUDE.md "확인되지 않은 것은 추측하지 말라"에 맞춰 데이터 문제를 숨기지 않기로 함
  - PROGRESS.md "미정"에 있던 "성취율 소수 오차 처리 방식"을 이번에 정함: frontend domain/completion.ts와 똑같이 별도 허용 오차 없이 double 값을 그대로 경계(40%, 50% 등)와 비교한다. 성취율 계산이 정수 점수/정수 반영비율의 곱·나눗셈이라 floating point 오차가 경계값에 걸릴 만큼 크지 않다고 보고 BigDecimal 등 더 복잡한 처리는 넣지 않음. CreditCalculationServiceTest에 frontend의 "반올림 전 값으로 판정한다"(39.6%→RISK, 49.9%→CAUTION, 50%→NORMAL) 테스트를 그대로 옮겨 확인함
- 막힌 점: 없음
- 다음 할 일: PROGRESS.md "다음 할 일" 2번 나머지(GET courses, GET required-courses) → 3번(과목 변경 API) → 4번(평가 API). 다 되면 VITE_USE_MOCK=false로 전체 전환하고 api-contract.md 예시와 실제 응답 비교

### 2026-10-28 — 공통 처리와 과목 검색·등록 API 구현
- 한 일:
  1) 공통 처리: com.learnershigh.common.DemoStudent(ID="0", 로그인 없어 전 모듈 공통으로 씀). com.learnershigh.common.exception에 ApiException(abstract)/ValidationException(400)/NotFoundException(404, fieldErrors 항상 빈 맵)/ErrorResponse(record)/GlobalExceptionHandler(@RestControllerAdvice)로 오류 응답을 { message, fieldErrors } 모양으로 통일. 성공 코드는 컨트롤러 메서드의 @ResponseStatus·리턴 타입으로 표현(조회 200 기본값, 등록 201)
  2) 과목 등록보다 먼저 생긴 결정: 데모 학생 식별자를 V4에서 넣은 'demo-student'에서 '0'으로 바꿈. V4는 이미 Flyway로 적용된 파일이라 고치지 않고 database/migrations/V5__update_demo_student_id.sql(UPDATE문)로 반영
  3) GET /api/student/credit/catalog?query= (api-contract.md 4.4): CourseCatalogRepository.findAllByOrderByIdAsc()로 291개를 전부 가져와 이름·질의어 양쪽의 공백을 지우고 contains로 맞춰 최대 10개 반환(공백 무시 부분일치, mocks/catalog.ts의 searchCatalog와 같은 방식). 291개 규모라 전체 조회 후 Java에서 필터링해도 문제없다고 보고 복잡한 SQL(REPLACE 등) 없이 구현
  4) POST /api/student/credit/courses (api-contract.md 4.5): frontend domain/courseRegistration.ts의 validateCourseDraft + mocks/credit.ts의 registerCourse 로직을 CourseRegistrationService로 그대로 포팅. catalogId 있으면 카탈로그에서 이름·유형을 가져오고(요청의 courseType은 무시), 없으면 customName·courseType(목록형 COMMON/GENERAL/CAREER/FUSION/CREATIVE 5개만 허용, SPECIALIZED는 카탈로그 선택으로만 들어옴)을 직접 검증. 같은 학년·학기 중복 이름 체크(공백·대소문자 무시)는 그 학기의 기존 과목을 전부 조회해 이름을 역으로 구해서 비교. 창체는 반영비율 0/0·gradeDisplay null로 강제 저장. 새로 등록한 과목은 평가가 없어 achievementRate=null, riskLevel=NO_DATA(창체는 NORMAL), requiredAverage는 필드 자체를 뺌(CourseItemResponse.getRequiredAverage()에 @JsonInclude(NON_NULL))
  5) 엔티티(CourseCatalog, StudentCourse)·리포지토리·DTO(CatalogItemResponse, CourseRegistrationRequest, CourseItemResponse)·컨트롤러(CreditCourseController) 추가. CourseType enum에 SPECIALIZED 포함(6개), CourseStatus·GradeDisplay enum 추가
- 바뀐 파일: backend/src/main/java/com/learnershigh/common/DemoStudent.java(신규), common/exception/{ApiException,ValidationException,NotFoundException,ErrorResponse,GlobalExceptionHandler}.java(신규), credit/entity/{CourseCatalog,StudentCourse,CourseType,CourseStatus,GradeDisplay}.java(신규), credit/repository/{CourseCatalogRepository,StudentCourseRepository}.java(신규), credit/dto/{CatalogItemResponse,CourseRegistrationRequest,CourseItemResponse,RiskLevel}.java(신규), credit/service/{CourseCatalogService,CourseRegistrationService}.java(신규), credit/controller/CreditCourseController.java(신규), backend/src/test/java/com/learnershigh/credit/service/CourseRegistrationServiceTest.java(신규), database/migrations/V5__update_demo_student_id.sql(신규)
- 확인 결과(확인하지 못한 것 포함):
  - 단위 테스트 14개(CourseRegistrationServiceTest, Mockito로 리포지토리 모킹, DB 없이 실행): 목록 과목 등록, 창체 반영비율 0/0 강제, 직접 입력 등록, catalogId 없음, 과목명 빈값, 중복 이름, 유형 없음, 학점<1, 반영비율 합≠100, 상태·표기방식·학기 오류, 복합 오류 — 전부 통과. 처음엔 3개가 UnfinishedStubbingException으로 실패했는데, when(...).thenReturn(Optional.of(helper())) 처럼 thenReturn 인자 안에서 helper가 또 when()을 부르는 Mockito 중첩 스터빙 문제였음 — helper 호출을 별도 줄로 빼서 해결
  - `./gradlew build` 전체 통과(HealthControllerTest 포함)
  - 실제 서버(Java 21 + MySQL)로 V5까지 Flyway 적용 확인 후 curl로 직접 호출: catalog 검색("공통국어"→2건, 공백 무시 "확률과통계"→확률과 통계 1건), 과목 등록 4가지(목록 과목 성공 201·requiredAverage 필드 없음 확인, 창체 성공 201·riskLevel NORMAL, 검증 오류 4개 동시 발생 400, 중복 이름 400, 없는 catalogId 400, 직접 입력 성공 201) 전부 api-contract.md와 같은 모양으로 응답. DB에 student_id='0'으로 저장됨도 확인. 검증용으로 만든 행(id 21~23)은 확인 후 지움
  - 확인 못 함: GET /required-courses, GET /summary 등 나머지 API는 이번에 만들지 않아서 프론트(VITE_USE_MOCK=false) 전체 연동은 아직 확인 못 함(의도적 — 이번엔 등록 기능만 범위)
- 결정과 이유:
  - 사용자가 지정한 설계(ApiException 2종 + @ExceptionHandler, 성공 코드는 리턴 타입/어노테이션으로 표현, 데모 학생 id="0")를 그대로 따름
  - catalog 검색은 Spring Data 파생 쿼리로 공백 무시 LIKE를 표현하기 어려워서(DB마다 REPLACE 함수가 다르고 복잡해짐), 291개 전부 가져와 Java 스트림으로 필터링함 — 이 규모에서는 성능 문제가 없다고 보고 단순한 쪽을 선택
  - credit_assessment·credit_completion_rule·credit_graduation_rule 엔티티는 이번 범위(등록 기능)에 안 써서 만들지 않음 — 다음 기능(조회 API, 계산 서비스)에서 필요할 때 추가
- 막힌 점: 없음
- 다음 할 일: PROGRESS.md "다음 할 일"의 나머지 — 계산 서비스, 조회 API(GET summary 등), 나머지 과목·평가 변경 API

### 2026-10-28 — 졸업/이수 기준값과 데모 학생 과목·평가 시딩 (V4)
- 한 일: PROGRESS.md "다음 할 일" 1번(남은 시연용 초기 데이터)을 database/migrations/V4__seed_demo_student_data.sql로 작성. credit_graduation_rule 1행(2025, 192/174/18), credit_completion_rule 6행(course_type별, effective_year 2026, COMMON만 min_achievement 40·caution_below_rate 50, 나머지는 NULL), credit_student_course 20행(1학년 1학기 10개 COMPLETED + 2학기 10개 IN_PROGRESS), credit_assessment 44행. 전부 frontend/src/mocks/creditStore.ts의 시연 데이터와 같은 값
- 바뀐 파일: database/migrations/V4__seed_demo_student_data.sql(신규), docs/PROGRESS.md(완료, 다음 할 일)
- 확인 결과(확인하지 못한 것 포함):
  - creditStore.ts를 다시 한 줄씩 대조하다가 "운동과 건강"을 처음에 실제 2022 교육과정 분류(진로선택=CAREER)로 잘못 넣었던 걸 발견. creditStore.ts와 api-contract.md 예시는 둘 다 GENERAL로 되어 있어(기존에 이미 문서·테스트로 고정된 값) GENERAL로 고쳐서 다시 생성함
  - `./gradlew bootRun`으로 실제 적용 확인: `Current version: 3` → `Migrating to "4 - seed demo student data"` → `Successfully applied 1 migration ... now at version v4`
  - DB에서 직접 확인: credit_student_course 20행·credit_assessment 44행. id=16이 통합과학2(기대값과 일치), id=8의 custom_name='체육'·catalog_id=NULL(카탈로그에 '체육1/체육2'만 있어 정확히 일치하는 이름이 없어 직접 입력으로 처리) 확인
  - 성취율을 손으로 다시 계산해 PRD·api-contract.md 예시와 대조: 통합과학2(id=16) = (25×30+50×20)÷50 = 35%(예시와 일치), 공통수학2(id=12) = (50×30+40×20)÷50 = 46%(예시와 일치)
- 결정과 이유:
  - student_id는 'demo-student'로 고정(문서에 특정 문자열이 정해진 적이 없어 새로 정함)
  - credit_completion_rule.effective_year=2026(PRD 1장 "2026학년도부터" 적용 문구 기준), credit_graduation_rule.effective_year=2025(PRD 1장 "2025학년도 고1부터 전면 시행" 기준) — 둘이 다른 연도인 이유는 PRD에 적힌 시행 시점이 서로 다르기 때문
  - catalog_id는 이름으로 서브쿼리 조회(실제 DB catalog 순서가 frontend mock 순서와 달라 숫자를 하드코딩하면 틀림 — PROGRESS.md "미정" 참고). student_course_id·assessment id는 빈 테이블에 이 파일 하나로만 순서대로 넣은 것이라 1~20, 1~44로 고정됨을 믿고 하드코딩함(AUTO_INCREMENT)
- 막힌 점: 없음
- 다음 할 일: PROGRESS.md "다음 할 일" 2번(공통: 데모 학생 고정 처리, 오류 응답 형식, 성공 코드)부터 — 실제 컨트롤러/서비스 코드 작성 시작

### 2026-10-28 — 전문교과 이수 기준 반영
- 한 일: 사용자가 알려준 전문교과 이수 기준("2026학년도부터는 선택과목에 준하는 전문교과는 출석률 2/3 이상만으로 학점 취득 가능")을 PRD 6장 이수 기준 표에 추가(전문교과 행: 최소 출석률 66.67%, 최소 성취율 없음). 이전 WORKLOG "표준 과목 목록 실데이터 시딩" 항목에서 "미정"으로 남겨뒀던 것 중 이 부분을 해결함
- 바뀐 파일: docs/PRD.md(1장 출처, 6장 이수 기준 표, 12장 미정), docs/PROGRESS.md(다음 할 일, 미정). DB·코드 변경 없음
- 확인 결과(확인하지 못한 것 포함): 사용자가 알려준 내용을 그대로 반영. 교육부 원문으로 별도 대조는 하지 않음(확인 못 함, PRD 1장 "출처와 한계"에 이미 있는 제약과 같음)
- 결정과 이유:
  - 사용자가 함께 알려준 "특성화고·산업수요맞춤형고는 교과 174학점 중 전문교과 80학점 이상 + 보통교과 64학점 이상 편성·이수"는 졸업 기준 쪽 정보라 이번 항목과 분리해서 처리함. 이건 credit_graduation_rule에 반영하지 않고 PRD 12장 "미정"에 "이번 범위 밖(일반고만 다룸)"으로 적어 둠 — 지금 이 기능은 일반고 기준(192/174/18)만 구현 대상이고(CLAUDE.md, hscredit.kr 페이지의 "일반고 편성 기준" 안내와도 일치), 전문교과를 catalog에 넣은 건 일반고 학생도 전문교과를 선택할 수 있어서일 뿐 특성화고 졸업 기준을 구현하겠다는 뜻은 아니었음. 학교 유형 구분이 필요해지면 그때 다시 설계해야 함(지금 credit_graduation_rule에는 학교 유형 컬럼이 없음)
  - credit_completion_rule에 전문교과 행을 넣을 때 min_achievement는 NULL(선택과목과 같음)로 하면 됨이 이번에 확정됨
- 막힌 점: 없음
- 다음 할 일: 데모 학생 과목·평가 초기 데이터(PROGRESS.md "다음 할 일" 1번) — 이제 전문교과 이수 기준도 정해졌으니 credit_completion_rule 시딩에 포함 가능

### 2026-10-28 — 표준 과목 목록 실데이터 시딩
- 한 일: credit_course_catalog에 실제 과목 목록을 채움. 한국교육과정평가원 고교학점제 홈페이지(https://www.hscredit.kr/curriculum/subjectInfo)의 과목별 상세안내 표를 받아와 과목명·교과(군)·교과유형을 추출(총 290개). 그중 135개가 "전문교과"(특성화고·마이스터고 편성)였는데, 사용자에게 포함 여부를 물어 "다 포함한다(290개 전체)"로 결정됨. 지금 course_type CHECK 제약(COMMON/GENERAL/CAREER/FUSION/CREATIVE)에는 전문교과 자리가 없어 V2__add_specialized_course_type.sql로 SPECIALIZED 값을 추가(컬럼도 VARCHAR(10)→VARCHAR(20), SPECIALIZED가 11자라 안 들어감). V3__seed_course_catalog.sql로 290개 + 창의적 체험활동(공식 목록에는 없어 수동 추가, 기존 frontend mock과 같은 방식) 1개 = 291개를 INSERT
- 바뀐 파일: database/migrations/V2__add_specialized_course_type.sql(신규), database/migrations/V3__seed_course_catalog.sql(신규), docs/PRD.md(1장 출처, 7장 course_type 값 목록, 12장 미정), docs/api-contract.md(courseType 값 표에 SPECIALIZED 추가), docs/PROGRESS.md(완료, 다음 할 일, 미정)
- 확인 결과(확인하지 못한 것 포함):
  - 페이지를 curl로 받은 원본 HTML(487KB)에 표가 서버 렌더링돼 있어 `<tr data-type= data-group= data-name=>` 속성을 정규식으로 그대로 파싱(LLM 요약 대신 — 290행 전체가 정확한지 요약 모델에 맡기면 누락·변형 위험이 있어서 원본 HTML을 직접 파싱함). 행 수 291(헤더 포함) 확인, 중복 과목명 없음 확인, 홑따옴표·& 등 SQL 이스케이프 필요한 문자 없음 확인
  - Chrome 확장이 연결돼 있지 않아 브라우저로 직접 열어 눈으로 재확인은 못 함(확인 못 함). curl 원본과 WebFetch 요약(상위 20개 예시) 결과가 일치하는 것으로 교차 확인함
  - `cd backend && ./gradlew bootRun`으로 실제 Flyway 적용 확인: `Current version: 1` → `Migrating to "2 - add specialized course type"` → `Migrating to "3 - seed course catalog"` → `Successfully applied 2 migrations ... now at version v3`. DB에서 `SELECT COUNT(*) FROM credit_course_catalog` → 291, `GROUP BY course_type` → SPECIALIZED 135 / CAREER 64 / FUSION 38 / GENERAL 35 / COMMON 18 / CREATIVE 1(합계 291, 기대값과 일치)
  - 한글이 mysql CLI에서 "?"로 보여 데이터 손상처럼 보였으나 `--default-character-set=utf8mb4`로 다시 조회하니 정상 표시, `CHAR_LENGTH`/`LENGTH`로 바이트 수 확인(예: "공통국어1" 5자 13바이트, 한글 1자=3바이트 계산과 일치) → 클라이언트 인코딩 설정 문제였을 뿐 데이터는 정상
  - 저작권: 사이트에 "저작권자: 한국교육과정평가원", "본 내용은 일반계 고등학교(일반고) 편성 기준"이라는 안내는 있으나 재배포 조건을 명시한 라이선스 표기(공공누리 등)는 페이지에서 찾지 못함(확인 못 함)
- 결정과 이유:
  - 전문교과 135개 포함 여부는 사용자에게 직접 물어 결정함(임의로 정하지 않음). 포함하기로 하면서 기존 설계(course_type 5개)를 넘어서게 돼 스키마 변경이 필요해짐
  - V1은 이미 Flyway로 실제 DB에 적용된 파일이라 고치지 않고 V2(스키마 확장), V3(데이터)로 분리해서 추가함
  - 전문교과 새 값 이름은 "SPECIALIZED"로 정함(기존 값들처럼 영어 대문자 스네이크 없는 단어 한 개)
  - 창의적 체험활동은 이 공식 290개 목록에 없다(KICE 분류상 "과목"이 아니라 별도 교육과정 영역). 기존 frontend mock(catalog.ts)이 이미 창체를 수동으로 1개 추가해 둔 방식과 똑같이 맞춰서 291번째 행으로 추가함
  - 전문교과의 이수 기준(credit_completion_rule 행)은 지금 정하지 않고 "미정"에 남김 — PRD 6장이 공통/선택과목만 다루고 있어 임의로 선택과목과 같다고 가정하지 않음
- 막힌 점: Chrome 확장 미연결로 브라우저 직접 확인은 못 함(위 "확인 결과" 참고, curl+WebFetch 교차 확인으로 대신함)
- 다음 할 일: 데모 학생 과목 20개·평가 44개 시딩(이때 catalogId를 실제 DB 값으로 다시 찾아 써야 함 — PROGRESS.md "미정" 참고), 졸업·이수 기준 시딩

### 2026-10-28 — DB 테이블 V1 작성
- 한 일: database/migrations/V1__create_credit_tables.sql 작성. PRD 7장의 5개 테이블(credit_course_catalog, credit_completion_rule, credit_graduation_rule, credit_student_course, credit_assessment)을 그대로 옮기고, 각 enum성 컬럼(course_type, status, kind, grade_display)에 CHECK 제약, FK(catalog_id, student_course_id), 범위 체크(credits≥1, weight 0~100, score≤max_score 등)를 추가. credit_assessment.student_course_id는 ON DELETE CASCADE로 둬서 "과목 삭제 시 평가도 함께 삭제"(api-contract.md 4.8) 요구를 DB 레벨에서도 보장함
- 바뀐 파일: database/migrations/V1__create_credit_tables.sql(신규), docs/PROGRESS.md(완료 체크리스트, 다음 할 일, 미정, 막힌 것)
- 확인 결과(확인하지 못한 것 포함):
  - 이 머신에 Java 21이 없어 ./gradlew flywayMigrate / bootRun을 실행할 수 없었음(확인 못 함). 대신 docker compose up -d로 MySQL(8.4)을 띄우고 mysql 클라이언트로 SQL 파일을 직접 실행해 문법·제약조건을 확인: 5개 테이블 모두 생성됨(SHOW TABLES). 잘못된 course_type(INVALID) INSERT → chk_catalog_course_type 위반으로 거부. credits=0 INSERT → chk_student_course_credits 위반으로 거부. score>max_score INSERT → chk_assessment_score 위반으로 거부. catalog_id FK로 정상 student_course INSERT 성공. student_course 삭제 시 연결된 credit_assessment 행이 cascade로 같이 삭제됨을 확인(삭제 후 COUNT(*)=0)
  - 확인 후 테스트로 넣은 행은 전부 지우고 5개 테이블을 DROP해 스키마를 다시 빈 상태로 되돌림 — Flyway가 자기 schema_history 없이 이미 존재하는 테이블을 만나 실패하는 걸 막기 위함(다음에 Java 21 설치 후 ./gradlew bootRun을 돌리면 Flyway가 V1을 처음부터 깨끗하게 적용해야 함, 이 부분은 아직 확인 못 함)
- 결정과 이유:
  - "미정"에 있던 주의 상한(50%) 저장 위치를 지금 결정: credit_completion_rule에 caution_below_rate(DECIMAL(5,2), NULL) 컬럼 추가. CLAUDE.md "이수 기준은 설정값으로 둔다"와 맞고, 기존 min_attendance/min_achievement와 같은 테이블·같은 패턴(과목유형·연도별 1행)이라 분리할 이유가 없었음. "미정"에서 이 항목 지움
  - credit_completion_rule, credit_graduation_rule에는 PRD 7장에 없던 surrogate PK(id)를 추가함(자연키만으로는 JPA 엔티티 매핑이 번거로워서). 자연키는 각각 UNIQUE(course_type, effective_year), UNIQUE(effective_year)로 보존
  - credit_assessment.task_id는 FK를 걸지 않음(기존 수행평가 시스템은 이 DB 밖에 있어 참조 무결성을 보장할 수 없음, PRD에도 "이번 단계는 비워 둠"이라고 되어 있음)
  - enum성 값은 MySQL ENUM 타입 대신 VARCHAR + CHECK로 둠(컬럼 길이·허용값이 SQL에 그대로 보여 유지보수가 쉽고, MySQL 8.4는 CHECK를 강제함)
- 막힌 점: Java 21 미설치로 Flyway/Gradle 경로를 통한 확인은 못 함. 다음에 백엔드를 처음 실행하는 사람이 Java 21을 설치하고 ./gradlew bootRun → Flyway가 V1을 적용하는지 반드시 확인해야 함
- 다음 할 일: 시연용 초기 데이터 V2(PROGRESS.md "다음 할 일" 1번)

### 2026-10-28 — 표준 과목 목록에서 학점 제거(항상 학생 입력)
- 한 일: credit_course_catalog(표준 과목 목록)에서 credits를 빼고, credit_student_course.credits만 남김. 학점은 학교 교육과정 편성에 따라 달라 전국 공통 값이 없고, 기존 api-contract.md 4.5에도 "목록 과목도 요청 값을 쓴다(학교 편성에 맞춰 바꿀 수 있음)"고 이미 적혀 있어 catalog.credits는 저장·판정에 쓰인 적이 없던 값이었음. 과목 등록 모달에서 목록 과목을 골라도 학점을 자동 채우지 않고 항상 직접 입력하도록 바꿈(이전엔 선택 시 표준 학점으로 자동 채움 + 수정 가능이었음)
- 바뀐 파일:
  - docs/PRD.md: 7장 credit_course_catalog 표에서 credits 제거(이유 한 줄 추가), 3·4(시나리오)·F2 설명에서 "학점 자동 채움" 문구 수정
  - docs/api-contract.md: CatalogItem 필드 표·DB 대응표·GET /catalog 예시에서 credits 제거
  - frontend/src/modules/credit/types.ts: CatalogItem에서 credits 제거
  - frontend/src/mocks/catalog.ts: CatalogSeed/SEEDS/매핑에서 credits 제거
  - frontend/src/modules/credit/components/CourseRegisterModal.tsx: 검색 결과의 학점 표시, 선택 시 setCredits(item.credits) 자동 채움, 안내 문구의 "학점" 제거
  - (ERD 아티팩트: 저장소 밖 claude.ai 아티팩트라 커밋 대상 아님)
- 확인 결과: npm run build(tsc -b) 통과. npm test → 7개 파일 68개 모두 통과(수정 불필요, catalog 응답의 credits를 단언하는 테스트가 없었음). npm run lint 경고 0개. frontend/src/mocks/credit.ts의 findCatalogItem 사용처(과목 등록 처리)는 name·courseType만 쓰고 credits는 항상 input.credits(요청값)를 써서 이번 변경과 무관함을 코드로 확인
- 결정과 이유: 사용자가 "학점은 학교마다 과목별로 다를 수 있어 학생(학교) 입력이 맞다"고 판단, catalog에 남겨두면 추천값을 그대로 쓰고 넘어가는 오입력 위험과 안 쓰이는 컬럼이라는 정합성 문제가 있어 완전히 제거하는 쪽으로 결정(자동완성 편의는 포기). 이수 기준(credit_completion_rule)·졸업 기준(credit_graduation_rule)은 "전국 공통"이어도 effective_year 축이 있어(교육과정 개정마다 바뀜) 테이블 2개로 유지하기로 함(CLAUDE.md "이수 기준은 설정값으로 둔다"와 일치) — 이 부분은 테이블 구조를 바꾸지 않음
- 막힌 점: 없음
- 다음 할 일: "미정"의 주의 상한(50%) 저장 위치는 아직 못 정함 — DB 테이블 V1 착수 전에 정해야 함

### 2026-10-28 — 성취율 오차 안내와 일정, 형식 정리
- 한 일: api-contract.md 1장 표 아래에 성취율 끝자리 부동소수점 오차 안내 한 줄(예: 음악 78.99999999999999), 표의 "숫자" 칸에 "(끝자리 오차 안내는 아래 참고)" 추가. PROGRESS "미정"에 성취율 소수 오차 처리 방식 추가. PRD 13장 일정 표에 "진행 (2026-10-28 기준)" 칸 추가(커밋 날짜로 확인한 사실만), 다음 단계(테이블과 seed, 백엔드 API, 날짜 미정) 한 줄. WORKLOG 형식 설명의 항목 이름을 CLAUDE.md 규칙에 맞춤("확인 결과(확인하지 못한 것 포함)", "막힌 점")
- 바뀐 파일: docs/api-contract.md(1장), docs/PROGRESS.md(미정), docs/PRD.md(13장), docs/WORKLOG.md(형식 설명, 이 항목). 코드 변경 없음
- 확인 결과: 음악 78.99999999999999가 api-contract.md 4.2 예시에 실제로 있음을 확인. 예시 JSON과 contract 표시는 그대로 두었고 npm test → 7개 파일, 68개 모두 통과(contract.test.ts 포함). 13장 진행 칸은 git 커밋 날짜(10-27: 문서·백엔드 뼈대, 10-28: 프론트 뼈대부터 API 명세까지)와 요일(10-27 화, 10-28 수)로 확인
- 결정과 이유: 13장은 원래 목표 칸을 지우지 않고 진행 칸을 덧붙임(계획과 실제를 같이 보이게). 목요일 행은 아직 오지 않아 "아직 하지 않음"
- 막힌 점: 없음
- 다음 할 일: "미정"의 주의 상한(50%) 저장 위치를 정하고 DB 테이블 V1

### 2026-10-28 — PROGRESS 정리, 작업 로그를 WORKLOG로 이동
- 한 일: PROGRESS.md의 "작업 로그" 섹션(62~324줄)을 그대로 docs/WORKLOG.md로 옮기고 PROGRESS에는 안내 한 줄만 둠. PROGRESS 맨 위에 "현재 상태" 3줄, "완료" 체크리스트는 항목당 한 줄(+ WORKLOG 항목 이름), "지금 하는 것" 한 줄. "다음 할 일", "막힌 것", "미정", "실행 방법"은 그대로. CLAUDE.md "작업 기록" 규칙을 PROGRESS(상태만)와 WORKLOG(로그, 항목당 20줄 안팎)로 나눔. PRD 최종 갱신 2026-10-28, 4장 시연 시나리오를 현재 구현 5단계로 바꿈(5단계 예시는 한국사2)
- 바뀐 파일: docs/WORKLOG.md(신규), docs/PROGRESS.md, CLAUDE.md(작업 기록 섹션), docs/PRD.md(머리말, 4장). 코드 변경 없음
- 확인 결과:
  - 옮긴 내용: 이전 PROGRESS(git HEAD)의 62줄~끝 263줄과 WORKLOG.md 263줄(이 항목 추가 전)을 diff로 비교 → 차이 없음. 바이트 비교에서는 줄바꿈만 다름(git 저장본 LF, 작업 폴더 CRLF). CR을 빼면 바이트까지 같음
  - 체크리스트 괄호 안의 실행 확인 내용은 모두 WORKLOG의 해당 항목에 같은 내용이 있어서 지움
  - PRD 4장 5단계 숫자: 임시 테스트로 mock을 실제 호출해 확인(한국사2(ID 14, 3학점)를 PATCH로 이수 완료 → 이수 완료 32 → 35, 수강 중 32 → 29, 남은 128 그대로, 남은 필수 과목 7 → 6(한국사2 빠짐), 교과 29 → 32). 임시 테스트 파일은 확인 후 지움(커밋 안 함)
  - 확인 못 함: 없음(문서만 바뀌어 빌드·테스트는 다시 돌리지 않음)
- 결정과 이유: WORKLOG.md는 옮긴 섹션을 한 글자도 바꾸지 않으려고 제목(#)을 따로 붙이지 않음(첫 줄이 "## 작업 로그 (최신이 위)"). "완료"에서 DB 테이블 V1 미완료 항목은 맨 아래로 옮김
- 막힌 점: 없음
- 다음 할 일: "미정"의 주의 상한(50%) 저장 위치를 정하고 DB 테이블 V1

### 2026-10-28 — API 명세 문서 추가
- 한 일:
  1) docs/api-contract.md 새로 작성: 공통 규칙(경로 접두사, camelCase, 문자열 ID, 날짜, 성공 코드 200/201/204, 오류 400 { message, fieldErrors }·404), 값과 화면 문구 대응(riskLevel, courseType, status, gradeDisplay, kind), 응답 객체 표(CreditSummary, SemesterCourses, RequiredCourses, CourseItem, CourseDetail, Assessment, CatalogItem), 엔드포인트 11개(GET summary, GET courses?gradeYear=&term=, GET required-courses, GET catalog?query=, POST courses, GET/PATCH/DELETE courses/{courseId}, POST courses/{courseId}/assessments, PUT·DELETE courses/{courseId}/assessments/{assessmentId})마다 요청·응답 예시, 검증 규칙과 오류 문구, 실패 응답. 계산 규칙(성취율·출석률·필요 평균 식, 7단계 판정 순서, 저장하지 않고 응답 때 계산, API는 이수 상태와 관계없이 계산값을 주고 화면·배너는 수강 중 과목만 씀)과 구현 참고 파일, DB 대응 표(응답 필드 ← PRD 7장 테이블·컬럼, 학생 구분은 credit_student_course.student_id, 데모 학생 1명 고정)
  2) 예시는 지어내지 않고 mock을 실제로 호출한 결과를 붙임: frontend/src/mocks/contractScenario.ts에 호출 순서 22단계(조회 → 등록 → 상태 변경 → 평가 추가·수정·삭제 → 과목 삭제)를 두고 그 결과 JSON을 문서에 넣음. 문서의 각 예시에 <!-- contract:id 상태코드 -->, <!-- contract-request:id --> 표시를 붙임
  3) frontend/src/mocks/contract.test.ts 추가: 문서의 요청 예시를 그대로 mock에 보내고, 상태 코드와 응답 본문이 문서 예시와 키·값까지 같은지 비교. 문서의 예시 표시와 호출 순서가 1:1인지도 확인
  4) PRD 8장을 "API 요약"으로 줄이고 상세는 api-contract.md로 연결(예시·검증 문구는 api-contract.md로 옮기고 8장에서 지움)
  5) types.ts 주석 3곳을 api-contract.md와 맞춤(파일 머리 설명, requiredAverage 조건, CourseDetail 설명). 필드 변경은 없음
- 바뀐 파일: docs/api-contract.md(신규), docs/PRD.md(8장), docs/PROGRESS.md, frontend/src/mocks/contractScenario.ts(신규), frontend/src/mocks/contract.test.ts(신규), frontend/src/modules/credit/types.ts(주석만)
- 확인 방법과 결과:
  1) npm test → 7개 파일, 68개 모두 통과(새로 2개: 예시 표시와 호출 순서 1:1, 22단계 응답 비교). 처음 돌렸을 때 "update-assessment-not-found: 요청 예시가 문서에 없음"으로 실패 → 문서에 그 요청 예시를 추가해 통과
  2) 테스트가 실제로 어긋남을 잡는지 확인: 문서의 47.85714285714286을 48로 일부러 바꿔 돌리면 course-detail-after-add에서 실패, 되돌리면 통과
  3) npm run build 통과(테스트 파일 포함 타입 검사), npm run lint 경고 0개
  4) types.ts와 문서 대조(직접 읽어서): CreditSummary, CourseItem, SemesterCourses, RequiredCourses, Assessment, AssessmentInput, CatalogItem, CourseRegistrationInput, CourseDetail의 필드 이름·타입·선택 여부가 문서 3장·4장 표와 모두 같음. 다른 점: PATCH 요청 본문 { status }는 types.ts에 이름 붙은 타입이 없고 api.ts에서 바로 만듦(동작에는 차이 없음). 오류 본문 { message, fieldErrors }는 types.ts가 아니라 src/api/errors.ts의 ApiError로 다룸
  확인 못 함: 실제 백엔드 응답(아직 없음)
- 결정과 이유:
  - 학기별 과목 조회는 mock·PRD대로 ?gradeYear=1&term=2 (사용자 결정)
  - 예시 JSON은 mock 응답을 그대로 쓰되 평가 객체만 id를 앞에 두도록 키 순서를 바꿈(테스트는 키 순서를 보지 않음)
  - mock에는 HTTP 상태 코드가 없어서 문서에 조회·수정 200, 생성 201, 삭제 204로 적고 201은 "미정"에 적음
  - 요청 문구의 "위험·주의 표시와 필요 평균은 수강 중 과목에만"은 mock 확인 결과 화면 동작이고, API 응답은 이수 완료 과목에도 riskLevel·requiredAverage를 그대로 줌 → 문서에 그대로 적고 "미정"에 적음
  - PRD 7장 credit_student_course에 student_id가 이미 있어 7장은 고치지 않음. 평가는 과목 FK로 학생이 정해짐
  - 주의 상한(50%)을 둘 컬럼이 PRD 7장에 없음 → 문서에는 설정값으로만 적고 "미정"에 적음
  - "미정"에서 과목 상세 API, API 오류 응답 형식 두 항목을 지움(문서로 확정)
- 막힌 점과 해결: 문서 초안의 "출석률 미달 RISK에는 필요 평균을 넣지 않는다"가 코드와 다름(성취율도 40 미만이면 넣음)을 코드 대조로 찾아 고침
- 다음 할 일: "다음 할 일"의 백엔드 구현 순서 1번(DB 테이블 V1)부터

### 2026-10-28 — 평가 수정 경로를 과목 아래로 통일
- 한 일: 평가 수정 API를 PUT /student/credit/assessments/{assessmentId}에서 PUT /student/credit/courses/{courseId}/assessments/{assessmentId}로 바꿈(평가 추가·삭제와 같은 모양). 그 과목의 평가가 아니면 404 "평가를 찾을 수 없습니다.", 없는 과목이면 404 "과목을 찾을 수 없습니다.". mock 핸들러, api.ts의 updateAssessment(courseId, assessmentId, input), 점수 입력 폼, PRD 8장 API 표를 고침
- 바뀐 파일: frontend/src/mocks/credit.ts, frontend/src/mocks/index.ts(주석 예시), frontend/src/mocks/assessmentUpdate.test.ts(신규), frontend/src/mocks/courseStatus.test.ts, frontend/src/modules/credit/api.ts, frontend/src/modules/credit/types.ts(주석), frontend/src/modules/credit/components/AssessmentForm.tsx, docs/PRD.md(8장 표), docs/PROGRESS.md
- 확인 방법과 결과:
  1) npm test → 6개 파일, 66개 모두 통과. 새 테스트: 통합과학2 실험 보고서 50 → 100점 수정 시 35% → 55% 정상 / 다른 과목 경로로 수정하면 404이고 값이 바뀌지 않음 / 없는 과목 404 / 득점 > 만점 400. 과목 삭제 테스트는 옛 PUT 경로로 404를 보던 것을 "저장소에서 그 과목의 평가가 지워졌는지" 직접 보도록 바꿈
  2) npm run build 통과, npm run lint 경고 0개
  3) headless Edge(CDP) 12개 항목 모두 통과: 통합과학2 패널에서 실험 보고서 "수정" → 폼 "평가 수정: 실험 보고서"(득점 50) → 100으로 저장 → 패널 "현재 성취율 55% 수강 중", 목록 "100 / 100", 폼 "평가 추가"로, 표 "통합과학2 공통 4 55% 수강 중", 배너 "이수 위험 과목 0개 · 주의 1개". 페이지 안에서 화면이 쓰는 api 모듈을 불러 공통영어2 경로로 통합과학2 평가 수정 → "404 평가를 찾을 수 없습니다.", 값은 100점 그대로(방금 화면에서 저장한 100점이 보여 같은 mock 저장소임을 확인). 새로고침 → 35% 이수 위험
  4) 같은 서버에서 이전 확인 스크립트 세 개도 다시 돌려 모두 통과: 점수 입력·평가 삭제 45개, 과목 등록 39개, 과목 상태 변경·삭제 32개
  확인 후 개발 서버 종료(5173 포트 비어 있음). 확인 못 함: 실제 API
- 결정과 이유: 백엔드 구현 전에 평가 API 경로를 모두 /courses/{courseId}/assessments 아래로 통일(사용자 결정). 수정도 삭제처럼 과목과 평가가 맞는지 확인함
- 막힌 점과 해결: 없음
- 다음 할 일: API 명세 문서(docs/api-contract.md), DB 테이블 V1과 시연용 데이터 V2, 백엔드 API

### 2026-10-28 — 과목 상태 변경과 삭제(mock) 추가
- 한 일:
  1) mock 저장소에 updateCourseStatus, removeCourse(그 과목의 평가도 함께 삭제) 추가. mock API PATCH /student/credit/courses/{courseId}(본문 { status }, 성공 시 바뀐 과목 하나, 상태 값이 틀리면 400 { message, fieldErrors: { status } }), DELETE /student/credit/courses/{courseId}(성공 시 본문 없음 204) 추가. 없는 과목은 둘 다 404. 클라이언트에 PATCH 메서드 추가, api.ts에 changeCourseStatus, deleteCourse 추가
  2) 과목 행을 누르면 열리는 패널의 과목 이름 아래에 "이수 완료로 변경" / "수강 중으로 되돌리기" 버튼과 "과목 삭제" 버튼. 과목 삭제는 2단계("이 과목을 삭제할까요? 입력한 평가도 함께 삭제됩니다. [삭제] [취소]"). 상태를 바꾸면 패널은 열린 채로 패널과 학점 현황 전체(요약, 과목 표, 남은 필수 과목, 경고 배너)를 다시 불러오고, 삭제하면 패널을 닫고 학점 현황을 다시 불러옴. 패널 정보 줄에 이수 상태 표시
  3) 창체 행도 클릭(또는 Enter)하면 패널이 열림. 창체 패널은 성취율·평가 목록·평가 추가 폼을 숨기고 상태 변경과 삭제만 보임(정보 줄도 "창체 · 3학점 · 수강 중", 비율 없음)
  4) 이수 완료로 바꾼 과목의 패널에는 필요 평균 안내와 면책 문구를 보이지 않게 함(배지가 "이수 완료"라서). 과목 표 아래 안내 문구를 "과목을 누르면 평가 점수 입력, 이수 상태 변경, 과목 삭제를 할 수 있습니다."로 바꿈
  5) PRD: 5장에 F2-1(과목 이수 상태 변경과 삭제) 추가, F1에 경고 배너는 수강 중 과목만 센다는 것, F2에 지난 작업에서 임의로 정했던 것(목록 과목은 유형만 잠그고 학점 조정 가능, 창체 처리, 미래 학기 이수 완료 허용, 지필 비율 10% 단위와 직접 입력, 직접 입력 유형 4개, 기본값, 이름 기준 중복 판정) 추가, 8장 API 표에 PATCH·DELETE /courses/{courseId}, GET /catalog 설명에 최대 10개·빈 검색어는 빈 배열, 9장에 시연용 표준 과목 목록 30개의 성격. PROGRESS "미정"의 "과목 등록 모달에서 임의로 정한 것" 항목 전체를 삭제(모두 PRD로 옮김). 이번 작업의 임의 결정도 PRD에만 적고 "미정"에는 추가하지 않음
- 바뀐 파일: frontend/src/mocks/(creditStore.ts, credit.ts, courseStatus.test.ts 신규), frontend/src/api/client.ts, frontend/src/modules/credit/(api.ts, CreditPage.tsx, components/AssessmentDrawer.tsx, AssessmentDrawer.module.css, CourseTable.tsx), docs/PRD.md(5장 F1·F2·F2-1, 8장, 9장), docs/PROGRESS.md
- 확인 방법과 결과:
  1) npm test → 5개 파일, 62개 모두 통과(새로 9개): 통합과학2 이수 완료로 변경 시 이수 완료 32 → 36, 수강 중 32 → 28, 남은 128, 교과 29 → 33, 필수 과목 7 → 6, 배너 위험 0 · 주의 1 / 되돌리면 처음 숫자 / 창체 상태 변경 시 창체 3 → 6 / 잘못된 상태 값 400 / 등록한 과목 삭제 시 학점·필수 과목이 등록 전으로 / 과목 삭제 시 그 과목 평가도 삭제(PUT이 404) / 이수 완료 과목 삭제 시 이수 완료·교과 학점 감소 / 없는 과목 PATCH·DELETE 404(이미 지운 과목 포함)
  2) npm run build 통과, npm run lint 경고 0개
  3) npm run dev(mock) 후 headless Edge(CDP) 32개 항목 모두 통과:
     - 통합과학2 행 → 패널의 과목 이름 아래 "이수 완료로 변경", "과목 삭제", 정보 줄 "공통 · 4학점 · 수강 중"
     - 이수 완료로 변경 → 이수 완료 36, 수강 중 28, 남은 128, 교과 33 / 174, 남은 필수 6과목(통합과학2 빠짐), 표 "통합과학2 공통 4 35% 이수 완료", 배너 "이수 위험 과목 0개 · 주의 1개", 버튼 "수강 중으로 되돌리기", 패널에 필요 평균 안내 없음
     - 되돌리기 → 이수 완료 32, 수강 중 32, 남은 128, 교과 29, 필수 7과목(통합과학2 이수 위험), 표 35% 이수 위험, 배너 위험 1 · 주의 1
     - 과목 삭제 → "이 과목을 삭제할까요?"와 [삭제] [취소] → 취소 → 패널과 버튼 원래대로, 표에 통합과학2 그대로(10행)
     - 신규 과목 등록으로 확률과 통계 등록(11행, 수강 중 36, 남은 124) → 그 행의 패널에서 과목 삭제 → 패널 닫힘, 10행, 학기 합계 32학점, 수강 중 32, 남은 128
     - 창의적 체험활동 행 → 패널 열림, 상태 변경·과목 삭제 버튼만 있고 성취율·평가 목록·평가 추가 폼 없음, 정보 줄 "창체 · 3학점 · 수강 중". 이수 완료로 변경 → 창체 6 / 18, 이수 완료 35
     - 새로고침 → 처음 숫자, 필수 7과목, 배너 위험 1 · 주의 1, 10행
     같은 서버에서 지난 확인 스크립트(점수 입력·평가 삭제 45개, 과목 등록 39개)도 다시 돌려 모두 통과
  스크린샷: 패널(수강 중), 이수 완료로 바꾼 뒤, 과목 삭제 확인, 과목 삭제 후, 창체 패널을 찍어 눈으로 봄(로컬 임시 폴더, 커밋 안 함). 확인 후 개발 서버 종료(5173 포트 비어 있음)
  확인 못 함: 상태 변경·삭제가 실패했을 때 오류 문구(mock에서는 실패하지 않음), 다른 학기(1학년 1학기 이수 완료 과목)를 수강 중으로 되돌리는 화면 동작(단위 테스트의 상태 변경으로만 확인), 좁은 화면(모바일) 배치, 실제 API
- 결정과 이유:
  - DELETE /courses/{courseId}의 성공 응답은 기존 평가 삭제(DELETE …/assessments/{id})와 같은 방식으로 맞춤: mock 핸들러가 null을 돌려주고 PRD에는 "204, 본문 없음"으로 적음. 클라이언트는 204면 본문을 읽지 않음(평가 삭제 때 만든 처리 그대로)
  - 상태 변경은 되돌릴 수 있어 확인 단계 없이 바로 적용, 확인 단계는 삭제에만 둠
  - 이수 완료 과목 패널에 필요 평균 안내를 계속 보여주면 배지("이수 완료")와 어긋나 보여서, 위험·주의 표시와 필요 평균 안내는 수강 중 과목에만 보이게 함(계산 결과 riskLevel은 그대로)
  - 위 결정은 모두 PRD(F1, F2, F2-1, 8장)에 적고 "미정"에는 추가하지 않음
- 막힌 점과 해결: 패널 코드를 고치는 긴 셸 명령이 중간에 끊겨(heredoc 따옴표 오류) 아무것도 바뀌지 않음 → git status로 확인한 뒤 파일 편집 도구로 하나씩 고침
- 다음 할 일: API 계약 문서(docs/api-contract.md), DB 테이블 V1과 시연용 데이터 V2, 백엔드 API와 계산 서비스

### 2026-10-28 — 신규 과목 등록 모달(mock) 추가
- 한 일:
  1) 시연용 표준 과목 목록 30개(공통 14, 일반선택 10, 진로선택 3, 융합선택 2, 창체 1. 현재 mock 과목 모두 포함)를 frontend/src/mocks/catalog.ts에 만들고 mock API GET /student/credit/catalog?query=(과목명 부분 일치, 공백 무시, 최대 10개) 추가. 시연용이라 공식 목록과 다를 수 있다는 주석을 남김
  2) 과목 등록 규칙을 순수 함수로 frontend/src/modules/credit/domain/courseRegistration.ts에 만듦: setWrittenWeight(지필 0~100 정수, 수행 = 100 − 지필), validateCourseDraft(과목명 필수, 같은 학기 같은 과목명 중복 불가, 학점 1 이상 정수, 창체가 아니면 비율 합 100). 모달과 mock 저장 함수가 같은 함수를 씀
  3) mock API POST /student/credit/courses: 목록 과목(catalogId)과 직접 입력(customName, courseType) 모두 받음. 검증 실패 시 기존과 같은 400 { message, fieldErrors }. 메모리 저장소에 과목 추가(insertCourse), 저장소 과목에 catalogId와 gradeDisplay 필드 추가
  4) 학점 현황 제목 줄 오른쪽에 "+ 신규 과목 등록" 버튼, 목업 구성의 모달(학기 칩 6개, 과목명 검색과 후보 목록, 자동 입력 안내 "표준 과목 정보로 교과(군)·유형·학점을 자동 입력했어요 · 교과(군) ○○", "목록에 없는 과목 직접 입력" 전환, 과목 유형 칩, 학점 −/+, 이수 상태 칩, 성적 산출 방식(지필 −/+와 숫자 칸, 수행 비율, 비율 막대), 성적 표기 방식 칩 3개). 필드 옆 오류 문구와 하단 "입력값을 확인하세요. 등록되지 않았습니다." 등록하면 모달이 닫히고 등록한 학기 탭(?term=)으로 이동, 요약·필수 과목·경고 배너·과목 표를 다시 불러옴. 평가가 없는 새 과목은 "미입력"으로 보임. Escape, 바깥 클릭, 취소, ×로 닫힘
  5) PRD: F2 성적 표기 방식 문구를 화면과 같은 세 선택지("성취도(A~E)만", "성취도 + 5등급 함께 표기", "A·B·C 3단계")로 맞춤, 7장 grade_display 값과 화면 문구 대응 추가, 8장에 GET /catalog 응답 예시, POST /courses 요청 예시(목록 과목에 credits 추가, 직접 입력 예시 새로 추가), 검증 규칙과 성공·실패 응답 설명 추가
- 바뀐 파일: frontend/src/mocks/(catalog.ts·courseRegistration.test.ts 신규, credit.ts, creditStore.ts), frontend/src/modules/credit/domain/(courseRegistration.ts·courseRegistration.test.ts 신규, types.ts: CourseStatus·GradeDisplay를 domain으로 옮김), frontend/src/modules/credit/(types.ts, api.ts, labels.ts, CreditPage.tsx, CreditPage.module.css, components/CourseRegisterModal.tsx·CourseRegisterModal.module.css 신규), docs/PRD.md(5장 F2, 7장, 8장), docs/PROGRESS.md
- 확인 방법과 결과:
  1) npm test → 4개 파일, 53개 모두 통과(새로 24개). 비율 연동(70→30, 0→100, 범위 밖 값 보정, 합계 항상 100), 검증(과목명, 중복(공백·대소문자 무시), 학점, 비율 합, 창체, 학기), mock 등록 후 요약(수강 중 36·남은 124 등), 이수 완료 등록 시 이수 완료·교과·창체 학점, 공통+수강 중은 필수 과목에 포함 / 공통+이수 완료는 제외, 직접 입력 등록, 중복 400과 실패 시 저장 안 됨, 다른 학기에는 같은 과목 등록 가능, 과목 검색
  2) npm run build 통과, npm run lint 경고 0개
  3) npm run dev(mock) 후 headless Edge(CDP) 39개 항목 모두 통과:
     - "+ 신규 과목 등록" 버튼 → 모달 열림, 학기 기본값 1학년 2학기, 표기 방식 3개 문구("성취도(A~E)만 | 성취도 + 5등급 함께 표기 | A·B·C 3단계")
     - "공통국어" 입력 → 후보 공통국어1, 공통국어2. 공통국어2 선택 → 안내 문구와 "교과(군) 국어", 유형 "공통" 선택·잠김, 학점 4, + 누르면 5(목록 과목도 학점 조정 가능)
     - 지필 + → 70 / 수행 30, 지필 칸에 0 → 수행 100, 0에서 − → 0 유지
     - 1학년 2학기에 이미 있는 공통국어2 등록 → 과목명 아래 "같은 학기에 이미 등록된 과목입니다.", 모달 유지
     - "확률" 검색 → 확률과 통계(일반선택) 선택, 수강 중으로 등록 → 모달 닫힘, 표에 "확률과 통계 일반선택 4 미입력 미입력" 행 추가(10 → 11행), 수강 중 32 → 36, 남은 학점 128 → 124, 학기 합계 36학점, 주소 ?term=1-2
     - 확률과 통계를 같은 학기에 다시 등록 → 같은 오류 문구, 모달 유지, 행 수 그대로
     - 2학년 1학기 선택 → 직접 입력 모드 → "AI 기초", 진로선택, 학점 2, 지필 0(수행 100), A·B·C 3단계로 등록 → 모달 닫힘, 2학년 1학기 탭으로 이동(?term=2-1), 표에 "AI 기초 진로선택 2 미입력 미입력", 수강 중 38, 남은 122
     - 새로고침 → 2학년 1학기 "등록된 과목이 없습니다", 수강 중 32, 남은 128, 1학년 2학기 10과목(확률과 통계 없음)
     같은 서버에서 지난번 점수 입력·삭제 확인 스크립트(45개)도 다시 돌려 모두 통과
  스크린샷: 검색 후보, 자동 입력, 중복 오류, 등록 후 표, 직접 입력 화면을 찍어 눈으로 봄(로컬 임시 폴더, 커밋 안 함). 확인 후 개발 서버 종료(5173 포트 비어 있음)
  확인 못 함: 화면에서 공통과목을 등록했을 때 남은 필수 과목 목록이 바뀌는 모습(단위 테스트로만 확인), 화면에서 이수 완료로 등록했을 때 이수 완료·교과·창체 학점이 바뀌는 모습(단위 테스트로만 확인), 화면에서 창체를 골랐을 때 성적 산출 영역이 숨는 모습, 키보드만으로 후보를 고르는 동작(방향키 이동은 만들지 않았고 Tab으로만 이동), 좁은 화면(모바일) 배치, 실제 API
- 결정과 이유: "미정"의 "과목 등록 모달에서 임의로 정한 것" 항목에 모아 적음(창체 처리, 지필 10% 단위와 직접 입력, 목록 과목은 유형만 잠그고 학점은 조정 가능, 미래 학기 이수 완료 허용, 이름 기준 중복 판정, 기본값, catalog 응답 모양, 시연용 목록). 그 밖에:
  - 같은 학기 중복은 모달에서 미리 막지 않고 저장할 때 mock(서버 역할)이 확인해 400으로 돌려주고, 모달은 그 fieldErrors를 필드 옆에 보여줌(모달은 다른 학기의 과목 목록을 갖고 있지 않아서)
  - 검색은 과목을 고르기 전, 검색어가 있을 때만 요청. 고른 뒤 입력칸을 고치면 선택이 풀리고 다시 검색
  - CourseStatus, GradeDisplay 타입을 domain/types.ts로 옮기고 API 타입(types.ts)에서 다시 내보냄(domain이 API 타입에 의존하지 않게)
- 막힌 점과 해결: 브라우저 확인 스크립트를 셸 heredoc 한 번에 쓰다가 명령이 길어 파일이 중간에 잘림 → 본문을 별도 파일로 써서 합침. 화면 문제는 없었고 39개가 첫 실행에 통과
- 다음 할 일: DB 테이블 V1과 시연용 데이터 V2, 백엔드 API와 계산 서비스

### 2026-10-28 — 평가 삭제 추가
- 한 일: 점수 입력 패널의 평가 목록 각 행에 "수정" 옆 "삭제" 추가. 브라우저 confirm 창 대신 2단계 방식: "삭제"를 누르면 그 행이 "(평가 이름) 정말 삭제할까요? [삭제] [취소]"로 바뀜. 삭제하면 패널(목록, 성취율, 위험 표시, 필요 평균 안내)과 학점 현황(요약, 경고 배너, 필수 과목 배지, 과목 표)을 다시 불러와 다시 계산된 값으로 바뀜. 수정 중인 평가를 지우면 폼이 "평가 추가"로 돌아감. mock API DELETE /student/credit/courses/{courseId}/assessments/{assessmentId}(성공 시 본문 없음, 그 과목의 평가가 아니면 404) 추가, PRD 8장 API 표에 추가
- 바뀐 파일: frontend/src/mocks/creditStore.ts(removeAssessment), frontend/src/mocks/credit.ts(DELETE 핸들러), frontend/src/mocks/credit.test.ts(삭제 테스트 3개), frontend/src/api/client.ts(DELETE 메서드, 204 처리), frontend/src/modules/credit/api.ts(deleteAssessment), frontend/src/modules/credit/components/AssessmentDrawer.tsx, AssessmentDrawer.module.css, docs/PRD.md(8장), docs/PROGRESS.md
- 확인 방법과 결과:
  1) npm test → 29개 모두 통과. 새 테스트: 통합과학2에서 수행평가 2를 삭제하면 48% → 35% 이수 위험, 필요 평균 45, 배너 위험 1 · 주의 1로 복귀 / 다른 과목의 평가 ID로 삭제하면 404 / 공통영어2의 평가 2건을 모두 삭제하면 성취율 null, NO_DATA
  2) npm run build 통과, npm run lint 경고 0개
  3) npm run dev(mock) 후 headless Edge(CDP) 확인 45개 모두 통과(기존 32개 + 삭제 13개):
     - "삭제" 클릭 → 행이 "수행평가 2 정말 삭제할까요?"와 [삭제] [취소]로 바뀜. [취소] → 원래 행, 평가 3건 그대로
     - "수정" 클릭으로 폼이 "평가 수정: 수행평가 2"가 된 상태에서 삭제 → 평가 2건, 패널 "현재 성취율 35% 이수 위험", "남은 평가에서 평균 45점 이상 받아야 이수 기준(40%)을 넘어요", 폼 제목 "평가 추가", 표 "통합과학2 공통 4 35% 이수 위험", 배너 "이수 위험 과목 1개 · 주의 1개"와 45점 안내 (추가 전 값으로 복귀)
     - 공통영어2의 평가 2건을 모두 삭제 → 패널 "등록된 평가가 없습니다", 성취율 "미입력", 표 "공통영어2 공통 4 미입력 미입력"(성취율, 배지)
     - 새로고침 → 통합과학2 35% 이수 위험, 배너 1 · 1, 공통영어2 72%로 처음 상태
  스크린샷을 찍어 확인 행과 미입력 화면을 눈으로 봄(로컬 임시 폴더, 커밋 안 함). 확인 후 개발 서버 종료(5173 포트 비어 있음)
  확인 못 함: 삭제가 실패했을 때 오류 문구가 나오는 모습(mock은 존재하는 평가 삭제에 실패하지 않음), 좁은 화면 배치, 실제 API
- 결정과 이유:
  - 확인 행은 행 전체(6칸)를 한 칸으로 합쳐 문구와 버튼을 보여줌. 다른 행의 수정/삭제는 그대로 둠
  - 삭제 API는 PRD 8장 PUT(/assessments/{id})과 달리 요청대로 과목 경로 아래(/courses/{courseId}/assessments/{assessmentId})에 둠. 과목이 맞지 않으면 404
  - 실제 API 모드에서 204 응답은 본문을 읽지 않고 undefined로 돌려주게 클라이언트를 고침
- 막힌 점과 해결: 없음
- 다음 할 일: DB 테이블 V1과 시연용 데이터 V2, 백엔드 API와 계산 서비스, 과목 등록 모달

### 2026-10-28 — 미정 항목 정리
- 한 일: 확정된 4개를 PRD에 반영하고 PROGRESS "미정"에서 지움(나머지 미정 항목은 그대로)
  - 큰 틀 이름 "학생부 관리" 확정: PRD 3장의 "정식 이름은 확정되지 않았다" 문구와 12장 미정 항목 제거
  - "주의" 기준 확정(공통과목 성취율 40% 이상 50% 미만, 40% 미만은 이수 위험): PRD F4의 "임시/미정" 표기 제거, 6장에 위험 단계 표 추가, 9장 시연 데이터 표 아래에 상태 기준 한 줄 추가, 12장 미정 항목 제거
  - 판정 순서: PRD F4에 순서 7단계를 적음(출석률 미달 → 이수 위험, 창체 → 정상, 평가 없음 → 미입력, 선택과목 → 정상, 40% 미만 → 이수 위험, 50% 미만 → 주의, 그 밖 → 정상). 코드(domain/completion.ts의 riskLevel)와 같은 순서
  - PRD 9장에 1학년 1학기 이수 완료 과목 표 추가(공통 7과목 24학점 + 체육 2 + 미술 3 + 창체 3)
- 바뀐 파일: docs/PRD.md(3장, 5장 F4, 6장, 9장, 12장), frontend/src/modules/credit/domain/rules.ts(주석의 "임시 값(미정)" 삭제), docs/PROGRESS.md
- 확인 방법과 결과: 코드에서 40, 50을 검색함(grep). 판정에 쓰는 40과 50은 frontend/src/modules/credit/domain/rules.ts의 COMPLETION_RULES에만 있고, 화면 문구의 "이수 기준(40%)"도 이 값을 읽어 씀(labels.ts). 테스트 파일과 mock 시연 데이터의 점수 외에는 없어서 코드를 옮길 것은 없었음. 주석만 바뀌어 다시 빌드하지는 않음(아래 평가 삭제 작업에서 npm test·build·lint를 다시 돌림)
- 결정과 이유: PRD 9장의 1학년 1학기 과목 표는 mock(frontend/src/mocks/creditStore.ts)에 들어 있는 과목 그대로 옮김
- 막힌 점과 해결: 없음
- 다음 할 일: 평가 삭제 기능, DB 테이블 V1과 시연용 데이터 V2

### 2026-10-28 — 이수 위험 계산과 점수 입력(mock) 추가
- 한 일:
  1) 계산 모듈: frontend/src/modules/credit/domain/에 화면·API와 무관한 순수 함수로 성취율, 출석률, 위험 단계(NORMAL/CAUTION/RISK/NO_DATA), 필요 평균을 PRD 6장대로 구현. 이수 기준(최소 출석률 66.67%, 공통 성취율 40%)과 "주의" 상한(임시 50%), 졸업 학점(192/174/18)은 domain/rules.ts 설정 객체 한 곳에만 둠. 평가 입력 검증(득점 0~만점, 종류별 반영 비율 합 ≤ 그 종류의 반영 비율)도 domain/validation.ts에 두고 폼과 mock이 같이 씀
  2) Vitest 5.0.5를 개발 의존성으로 추가하고 `npm test` 스크립트 추가. PRD 6장 테스트 케이스 7개를 그대로 옮기고, 추가 규칙·검증·mock 데이터 테스트를 더함(총 26개)
  3) mock을 평가 데이터 기반으로 바꿈: src/mocks/creditStore.ts 메모리 저장소(과목 + 평가 원본만 있음)에서 summary, courses, required-courses 응답을 계산 모듈로 만듦. 성취율 숫자는 하드코딩하지 않음. 1학년 1학기 이수 완료 10과목(교과 29 + 창체 3) 추가. 평가 추가(POST)·수정(PUT) mock과 점수 입력 패널용 과목 상세(GET /courses/{courseId}) mock 추가. mock 클라이언트가 메서드와 경로 변수(:courseId)를 다루도록 바꿈
  4) 점수 입력 화면: 과목 표의 행(창체 제외)을 누르면 오른쪽 패널이 열림. 현재 성취율과 상태, 위험 과목이면 필요 평균 안내, 면책 문구, 평가 목록(미입력 표시, 수정 버튼), 평가 추가/수정 폼(종류, 이름, 반영 비율, 만점, 득점, 날짜). 저장하면 요약·경고 배너·필수 과목 배지·과목 표·패널이 다시 계산되어 바뀜. Escape, 바깥 클릭, 닫기 버튼으로 닫힘
  5) 성취율은 정수로 반올림해 표시하고 판정은 반올림 전 값으로 함. 평가가 없는(또는 모두 미입력인) 과목은 성취율 자리에 "미입력"
  6) PRD 8장에 GET /required-courses 응답 예시 추가({ remainingCount, courses })
- 바뀐 파일: frontend/package.json, frontend/package-lock.json(vitest), frontend/src/modules/credit/domain/(rules.ts, types.ts, completion.ts, validation.ts, completion.test.ts 신규), frontend/src/mocks/(creditStore.ts·credit.test.ts 신규, credit.ts, index.ts), frontend/src/api/(client.ts, errors.ts 신규, useAsync.ts), frontend/src/modules/credit/(types.ts, api.ts, labels.ts, CreditPage.tsx, CreditPage.module.css, components/AssessmentDrawer.tsx·AssessmentDrawer.module.css·AssessmentForm.tsx 신규, components/CourseTable.tsx, CourseTable.module.css, RiskAlertBanner.tsx), frontend/src/styles/tokens.css(--color-overlay 추가), docs/PRD.md(8장), README.md, docs/PROGRESS.md
- 확인 방법과 결과:
  1) frontend에서 npm test → 2개 파일, 26개 테스트 모두 통과. PRD 6장 케이스 1~7 포함(1: 30% 이수 위험, 2: 45% 주의, 3: 미입력, 4: NULL 제외, 5: 필요 평균 45, 6: 선택과목 출석률 60% 이수 위험, 7: 수행 100% 정상 계산). mock 데이터 테스트에서 요약 숫자, 1학년 2학기 9과목 성취율·상태, 1학년 1학기 합계, 통합과학2 평가 추가 후 48% 주의 확인
  2) npm run build → 통과(타입 오류 없음). npm run lint(oxlint) → 경고 0개. 출력이 비어 있어서 일부러 debugger 문을 넣은 임시 파일로 린트가 실제로 잡는 것을 확인한 뒤 파일을 지움
  3) npm run dev(mock) 후 Node 스크립트로 headless Edge를 CDP로 조종해 32개 항목 확인, 모두 통과:
     - 기존 숫자: 32 / 192학점 이수, 교과 29 / 174학점, 창의적 체험활동 3 / 18학점, 남은 학점 128학점, 표 "통합과학2 공통 4 35% 이수 위험", "공통수학2 공통 4 46% 주의", 배너 "이수 위험 과목 1개 · 주의 1개"와 "남은 평가에서 평균 45점 이상 받아야 이수 기준(40%)을 넘어요"
     - 1학년 1학기 탭: 10과목 모두 "이수 완료", 학기 합계 32학점
     - 통합과학2 행 클릭 → 패널 열림, "현재 성취율 35% 이수 위험", 필요 평균 45점 안내, 면책 문구, 평가 2건
     - 수행, 수행평가 2, 반영 20, 만점 100, 득점 120 입력 후 저장 → "득점은 만점(100점) 이하여야 합니다."와 "입력값을 확인하세요. 저장되지 않았습니다." 표시, 평가 2건 그대로, 패널과 표 모두 35% 이수 위험 그대로
     - 득점을 80으로 바꿔 저장 → 패널 "현재 성취율 48% 주의", 평가 3건, 표 "통합과학2 공통 4 48% 주의", 배너 "이수 위험 과목 0개 · 주의 2개", 필수 과목 배지 "통합과학2 주의", 폼 칸 비워짐
     - Escape로 패널 닫힘
     - 새로고침 → 통합과학2 35% 이수 위험, 배너 "이수 위험 과목 1개 · 주의 1개"로 처음 상태 복귀
  스크린샷: 1학년 1학기 표, 패널 열림, 득점 오류, 저장 후 화면을 찍어 눈으로 봄(로컬 임시 폴더에만 있고 커밋하지 않음). 전체 페이지를 찍는 방식이라 어두운 덮개가 창 높이까지만 덮인 것처럼 찍히는데, 실제 창에서는 덮개가 화면 전체에 고정됨
  확인 후 개발 서버 종료(5173 포트 비어 있음 확인)
  확인 못 함: "미입력" 과목이 화면 표에 나오는 모습(시연 데이터에 평가가 하나도 없는 과목이 없음. 판정은 단위 테스트로만 확인), 필요 평균이 100을 넘을 때의 "남은 평가로는 기준 도달이 어렵습니다" 문구가 화면에 나오는 모습(문구 함수만 있고 시연 데이터로는 안 나옴), 반영 비율 초과 오류가 화면에 나오는 모습(검증 함수는 단위 테스트로 확인), 평가 수정(PUT)을 화면에서 저장하는 동작, 좁은 화면(모바일) 배치, 실제 API(백엔드 없음)
- 결정과 이유:
  - 1학년 2학기 평가 구성: 9과목 모두 PRD 9장 성취율이 정확히 나오도록 점수를 정함. 공통수학2와 통합과학2는 지필 60/수행 40이고 입력된 반영 비율 합 50%(지필 중간 30 + 수행 20). 통합과학2는 수행을 20%만 써서 수행 20%를 더 넣을 수 있음. 공통국어2·공통수학2에는 득점이 비어 있는 기말고사(30%)를 넣어 미입력 평가 표시를 볼 수 있게 함. 과학탐구실험2, 운동과 건강, 음악은 수행 100%
  - 1학년 1학기: 공통 7과목(공통국어1, 공통수학1, 공통영어1 각 4, 한국사1 3, 통합사회1, 통합과학1 각 4, 과학탐구실험1 1 = 24) + 일반선택 2과목(체육 2, 미술 3) + 창체 3. 이름과 점수는 시연용 임의 값
  - 과목 ID: 1학년 1학기 1~10, 2학기 11~20 (PRD 8장 required-courses 예시의 ID도 이에 맞춤)
  - 위험 단계 판정 순서: 출석률 미달 → 이수 위험(모든 유형), 창체 → 정상(평가 없음), 성취율 없음 → 미입력, 공통과목만 성취율로 위험/주의 판정. 출석률을 먼저 보는 것은 PRD F4와 6장 테스트 6 사이의 해석이라 "미정"에 적음
  - 필요 평균은 성취율 미달로 이수 위험인 과목에만 계산해 응답에 넣음(PRD 8장 예시처럼). 화면에서는 "이상 받아야"라서 소수점은 올림해 정수로 표시
  - 경고 배너 개수는 수강 중인 과목만 셈(이수 완료 과목은 이미 이수했으므로)
  - 이수 완료 과목도 행을 누르면 패널이 열리고 점수를 고칠 수 있음(막을 근거가 PRD에 없음). 창체 행은 평가가 없어 열리지 않음
  - 점수 입력 패널은 모달 대신 오른쪽 드로어로 함. 과목 표를 가리지 않고 저장 결과(배너, 표)를 옆에서 바로 볼 수 있어서
  - 검증은 폼에서 먼저 하고 mock 저장 함수에서도 같은 함수로 다시 함(서버 검증 흉내). 실패하면 400 오류로 항목별 문구를 돌려줌
  - 저장 후 다시 불러올 때 화면이 "불러오는 중"으로 깜빡이지 않게 useAsync가 다시 불러오는 동안 이전 데이터를 보여주도록 바꿈(학기를 바꿀 때는 기존처럼 로딩 표시)
  - mock 응답은 structuredClone으로 복사해서 넘김(화면이 저장소 객체를 직접 잡지 않게)
  - ApiError를 src/api/errors.ts로 분리(mocks와 api/client 사이 순환 import를 피하려고)
  - 판정용 상수 COMMON_MIN_ACHIEVEMENT(labels.ts)는 지우고 domain/rules.ts의 COMPLETION_RULES를 쓰게 함
- 막힌 점과 해결: 브라우저 확인 첫 실행에서 3개 실패 → 화면 값은 맞았고(출력에 "48% 주의", "통합과학2 주의"가 찍힘), 확인 스크립트를 셸 heredoc으로 만들면서 정규식의 역슬래시가 빠져 공백 정규화가 안 된 것이 원인. 스크립트를 고쳐 새 페이지에서 처음부터 다시 돌려 32개 모두 통과
- 다음 할 일: DB 테이블 V1과 시연용 데이터 V2(mock 시연 데이터를 그대로 옮김), 백엔드 API와 계산 서비스(domain/ 규칙과 같게), 과목 등록 모달

### 2026-10-28 — 학점 현황 화면(mock) 추가
- 한 일: frontend/src/modules/credit/에 학점 현황 화면을 만듦. 왼쪽은 졸업 학점 진행바(이수 완료/수강 중/남은 학점), 교과·창체 학점, 남은 필수 이수 과목 체크리스트(배지: 수강 중/주의/이수 위험)이고, 오른쪽은 경고 배너, 학기 탭(1-1~3-2), 선택 학기 과목 표(과목명, 유형, 학점, 현재 성취율, 상태)와 학기 합계. "주간 학습" 열은 만들지 않음. 위험 표시가 있는 세 곳(배너, 필수 과목, 과목 표) 아래에 "참고용 예측이며 학교의 공식 판정이 아닙니다" 표시. 로딩/빈 상태/오류(다시 시도 버튼) 상태. PRD 9장 시연 데이터로 mock 작성. API 함수 getSummary, getCourses(gradeYear, term), getRequiredCourses(mock 또는 /api/student/credit/...)
- 바뀐 파일: frontend/src/api/client.ts(query 파라미터, mock 지연 300ms), frontend/src/api/useAsync.ts(신규), frontend/src/mocks/index.ts, frontend/src/mocks/credit.ts(신규), frontend/src/modules/credit/(CreditPage.tsx, CreditPage.module.css, types.ts, api.ts, labels.ts, components/ 아래 StatusBadge, Disclaimer, StateMessage, SummaryCard, RequiredCourseList, RiskAlertBanner, SemesterTabs, CourseTable와 각 .module.css), frontend/src/styles/tokens.css(--color-risk-border, --color-caution-border 추가), docs/PROGRESS.md
- 확인 방법과 결과:
  1) frontend에서 npm run build → 통과(타입 오류 없음). npx oxlint → 경고 0개(처음에는 useAsync에서 경고 3개가 나와 구조를 고침)
  2) npm run dev 후 Node 스크립트로 headless Edge를 CDP로 조종해 /credit을 열고 화면 텍스트를 확인함. 18개 항목 모두 통과: 로딩 문구 표시, "32 / 192학점 이수", "교과 29 / 174학점", "창의적 체험활동 3 / 18학점", 이수 완료 32·수강 중 32·남은 학점 128, 표의 "통합과학2 공통 4 35% 이수 위험", "공통수학2 공통 4 46% 주의", "남은 필수 이수 과목 7과목"(목록 7개), 필수 과목별 배지, 배너 "이수 위험 과목 1개 · 주의 1개", 면책 문구 3곳, "주간 학습" 없음, "학기 합계 32학점"
  3) 같은 스크립트로 "2학년 1학기" 탭을 클릭 → "등록된 과목이 없습니다" 표시, 표 사라짐, 주소가 /credit?term=2-1로 바뀜. 새로고침 후에도 2학년 1학기 선택 유지. 1학년 2학기를 다시 누르면 표가 다시 나옴
  4) 오류 상태: VITE_USE_MOCK=false로 개발 서버를 5174 포트에 따로 띄우고 백엔드는 끈 상태에서 /credit을 엶 → 세 영역 모두 "데이터를 불러오지 못했습니다." + "다시 시도" 버튼. vite 로그에서 /api/student/credit/summary, /courses?gradeYear=1&term=2, /required-courses 세 경로로 프록시 요청이 나간 것 확인(백엔드 API가 없어 실제 응답은 확인 못 함)
  스크린샷: headless Edge로 1학년 2학기 화면과 2학년 1학기(빈 상태) 화면을 찍어 배치를 눈으로 봄(로컬 임시 폴더에만 있고 커밋하지 않음). 목업과 시각적으로 같은지에 대한 최종 판단은 사용자가 직접 확인 예정
  확인 후 개발 서버 두 개 종료(5173, 5174 포트 비어 있음 확인). "다시 시도" 버튼을 눌러 재요청되는 동작은 확인 못 함. 화면 폭이 좁을 때(모바일) 배치는 확인 못 함
- 결정과 이유:
  - 선택한 학기를 주소 쿼리(?term=1-2)에 둠: 새로고침해도 탭이 유지되고 브라우저 확인도 쉬움. 쿼리가 없으면 데모 학생의 현재 학기(1학년 2학기)
  - required-courses 응답 모양은 PRD에 예시가 없어 { remainingCount, courses }로 임시로 정하고 "미정"에 적음
  - mock에는 1학년 2학기 과목만 넣음. 1학년 1학기 이수 완료 과목은 구성이 정해지지 않아 요약 숫자(32학점, 교과 29, 창체 3)에만 반영. 그래서 1학년 1학기 탭도 지금은 "등록된 과목이 없습니다"가 나옴
  - 배너는 목업처럼 오른쪽 패널 맨 위에 둠. 과목별 문구는 남은 필수 과목 데이터에서 만들어서 다른 학기 탭을 눌러도 유지됨. "주간 학습" 내용은 빼고 성취율과 필요 평균만 표시. 필요 평균(45점)은 PRD 8장 응답 예시의 requiredAverage 값을 mock에 넣은 것
  - 배너 문구의 "이수 기준(40%)"은 화면 표시용 상수(labels.ts의 COMMON_MIN_ACHIEVEMENT)이고, 판정은 데이터의 riskLevel을 그대로 씀
  - 창의적 체험활동은 성취율이 없어 "—"와 "수강 중"으로 표시(목업과 같음)
  - mock 응답에 300ms 지연을 줘서 로딩 상태가 실제로 보이게 함
  - 과목 등록 모달은 이번 범위가 아니라서 목업의 "신규 과목 등록" 버튼도 넣지 않음
- 막힌 점과 해결: 첫 화면 확인에서 1건 실패 → 화면 문제가 아니라 확인 스크립트가 표 칸 사이 탭 문자를 정규화하지 않아서였음. 스크립트를 고쳐 다시 돌려 18개 모두 통과
- 다음 할 일: DB 테이블 V1과 시연용 데이터 V2, 학점 현황 API 백엔드 구현, 과목 등록 모달

### 2026-10-28 — 참고 이미지를 git 추적에서 제외
- 한 일: .gitignore에 `docs/references/*`와 `!docs/references/.gitkeep` 추가, CLAUDE.md 규칙에 참고 이미지 커밋 금지 한 줄 추가, PROGRESS.md "미정"에서 참고 이미지 항목 삭제. 이미지 파일 4개는 삭제하거나 옮기지 않고 로컬 docs/references/에 그대로 둠
- 바뀐 파일: .gitignore, CLAUDE.md, docs/PROGRESS.md
- 확인 방법과 결과: git status --short에 이미지 4개가 나오지 않음(.gitignore만 수정으로 표시). git check-ignore -v로 4개 모두 .gitignore의 `docs/references/*` 규칙에 걸리는 것 확인. git ls-files docs/references → .gitkeep만 추적됨
- 결정과 이유: 참고 이미지(목업 2개, 기존 수행평가 캡처 2개)는 로컬에만 두고 커밋하지 않음. 기존 앱 캡처에 개인 이름이 보이기 때문
- 막힌 점과 해결: 없음
- 다음 할 일: DB 테이블 V1과 시연용 데이터 V2, 학점 현황 화면(mock).

### 2026-10-28 — 프론트 뼈대와 큰 틀 레이아웃 추가
- 한 일: create-vite(react-ts)로 frontend/ 생성(npm, workspaces 없음), react-router-dom 추가. 상단 아이콘 내비게이션 + 본문 레이아웃, 모듈 라우트 /credit, /tasks, /records, /grades (/와 없는 주소는 /credit으로 이동). /credit은 "학점 현황" 자리만, 나머지 셋은 "준비 중" 페이지. 디자인 값은 src/styles/tokens.css, 큰 틀 이름은 src/config/app.ts의 APP_NAME 하나. VITE_USE_MOCK을 보는 얇은 API 클라이언트(src/api/client.ts)와 빈 mock 목록(src/mocks/index.ts). 개발 서버 /api 프록시. PRD 11장 버전 기록, README 프론트 실행 방법 추가
- 바뀐 파일: frontend/ 전체(package.json, package-lock.json, vite.config.ts, index.html, tsconfig*.json, .oxlintrc.json, .gitignore, public/favicon.svg, src/main.tsx, src/router.tsx, src/vite-env.d.ts, src/config/app.ts, src/styles/tokens.css, src/styles/global.css, src/layout/*(AppLayout, PageHeader, ComingSoonPage, icons, navItems), src/modules/credit/CreditPage.*, src/modules/tasks/TasksPage.tsx, src/modules/records/RecordsPage.tsx, src/modules/grades/GradesPage.tsx, src/api/client.ts, src/mocks/index.ts), .env.example, README.md, docs/PRD.md, docs/PROGRESS.md
- 확인 방법과 결과:
  1) frontend에서 npm run build → 통과(tsc -b 타입 오류 없음, vite build 성공)
  2) npm run dev → "VITE v8.3.5 ready", curl http://localhost:5173/ → 200
  3) curl로 /credit, /tasks, /records, /grades → 모두 200 text/html. 이것만으로는 화면을 알 수 없어 headless Edge로 각 주소를 직접 열어 DOM을 확인함: 각각 h1이 학점 현황/수행평가/생기부 관리/성적 관리이고 해당 메뉴가 활성 상태. 주소를 직접 여는 것이 새로고침과 같은 상황이라 새로고침 시 라우트 유지도 이것으로 확인함(개발 서버 기준)
  4) MySQL과 백엔드(bootRun)를 켠 상태에서 curl http://localhost:5173/api/health → HTTP 200, {"status":"ok"}
  확인 후 개발 서버와 백엔드 종료(8080, 5173 포트 비어 있음 확인). 화면 스크린샷 확인은 못 함. 배포용 빌드(dist)를 서버에 올렸을 때의 새로고침은 확인 못 함. VITE_USE_MOCK=false로 실제 API를 부르는 경로는 아직 호출하는 화면이 없어 확인 못 함
- 결정과 이유:
  - 색상은 docs/references 이미지에서 픽셀 값을 뽑아 정함: 내비 #000000, 페이지 배경 #242629(기존 캡처), 패널 #1a1f25, 포인트 #4ff0f7, 진행바 #60e5f1/#2b7b82, 위험 #f38c8e(목업). 주의(노란색) #e8c25a는 목업에서 정확히 뽑지 못해 눈대중으로 정함
  - .env는 저장소 루트 하나만 쓰도록 vite.config의 envDir을 '..'로 둠(백엔드와 같은 .env를 공유해 파일이 둘로 나뉘지 않게)
  - 아이콘만 있는 내비라 각 아이콘에 title과 aria-label로 모듈 이름을 붙임. 오른쪽 사용자 자리는 로그인 전 단계라 "데모 학생"으로 고정
  - 공통 "준비 중" 페이지(src/layout/ComingSoonPage.tsx)를 만들고 세 모듈은 각자 폴더에서 이것을 씀(모듈 폴더 분리 규칙 유지)
  - 탭 제목(document.title)은 APP_NAME으로 main.tsx에서 설정함(이름을 한 곳에서만 정의하기 위해 index.html에는 넣지 않음)
  - 템플릿의 예제 파일(App.tsx, App.css, index.css, assets, icons.svg, README.md)은 삭제함
- 막힌 점과 해결: TaskStop으로 작업을 멈춘 뒤에도 java(8080)와 node(5173) 프로세스가 남음 → 포트를 점유한 프로세스를 직접 종료하고 포트가 빈 것을 확인함
- 다음 할 일: DB 테이블 V1과 시연용 데이터 V2, 학점 현황 화면(mock)

### 2026-10-27 — 백엔드 뼈대 추가
- 한 일: Spring Initializr로 backend/ 생성(Spring Boot 4.1.2, Java 21, Gradle Wrapper Kotlin DSL, 패키지 com.learnershigh, 도메인 패키지 common·credit). GET /api/health 컨트롤러와 @WebMvcTest 테스트 작성. application.yml(DB 접속은 환경 변수, ddl-auto none, Flyway 경로 ../database/migrations), docker-compose.yml(mysql:8.4, 포트 3307), .env.example, README.md 작성. PRD 11장에 설치 버전 기록
- 바뀐 파일: backend/ 전체(build.gradle.kts, settings.gradle.kts, gradlew, gradlew.bat, gradle/wrapper/*, .gitattributes, src/main/java/com/learnershigh/BackendApplication.java, common/controller/HealthController.java, credit/package-info.java, src/main/resources/application.yml, src/test/java/com/learnershigh/common/controller/HealthControllerTest.java), database/migrations/.gitkeep, docker-compose.yml, .env.example, README.md, docs/PRD.md, docs/PROGRESS.md
- 확인 방법과 결과:
  1) docker compose up -d → docker compose ps에서 (healthy), 컨테이너 안에서 SELECT VERSION() → 8.4.13, DATABASE() → learnershigh_credit
  2) MySQL 컨테이너를 멈춘 상태에서 ./gradlew clean build → BUILD SUCCESSFUL, 테스트 1개 통과(실패 0)
  3) MySQL을 다시 켜고 ./gradlew bootRun → Flyway "Database: jdbc:mysql://localhost:3307/learnershigh_credit (MySQL 8.4)", "Successfully validated 0 migrations", "Schema `learnershigh_credit` is up to date" 로그 확인. 폴더가 비어 있어 "No migrations found" 경고가 나옴(정상). 경로를 못 찾을 때 나오는 "Skipping filesystem location" 경고는 없었음. 이 실행으로 DB에 flyway_schema_history 테이블이 생성됨
  4) curl http://localhost:8080/api/health → HTTP 200, {"status":"ok"}
  확인 후 서버 종료. MySQL 컨테이너는 계속 실행 중으로 둠. 저장소 루트 등 backend 밖에서 실행하는 경우는 확인 못 함
- 결정과 이유:
  - Spring Boot 4.1.2: 작업 시점 start.spring.io의 기본(최신 안정) 버전
  - Boot 4는 테스트 스타터가 모듈별로 나뉘어 @WebMvcTest를 쓰려면 spring-boot-starter-webmvc-test가 필요해서, spring-boot-starter-test와 함께 추가함. Initializr가 넣은 data-jpa-test, flyway-test, validation-test는 지금 쓰지 않아 뺌
  - Initializr 기본 @SpringBootTest(contextLoads)는 DB가 있어야 돌아서 삭제함(DB 없이 build 통과 조건)
  - Flyway 경로는 FLYWAY_LOCATIONS 환경 변수로 바꿀 수 있게 하고 기본값을 filesystem:../database/migrations로 둠(bootRun은 backend 폴더에서 실행되므로)
  - docker-compose의 DB 사용자와 비밀번호는 .env의 DB_USERNAME, DB_PASSWORD를 그대로 써서 앱 설정과 값이 한 군데에서 맞춰지게 함. 값이 없으면 compose가 오류를 냄
  - JPA open-in-view는 false로 둠(요청에는 없었지만 컨트롤러 밖에서 지연 로딩이 일어나지 않게 하려는 기본 설정)
- 막힌 점과 해결: TaskStop으로 bootRun을 멈춘 뒤에도 java 프로세스가 남아 8080을 계속 점유함 → 프로세스를 직접 종료하고 8080이 비었는지 확인함
- 다음 할 일: 프론트 뼈대와 큰 틀 레이아웃, 그다음 DB 테이블 V1과 시연용 데이터 V2

### 2026-10-27 — PRD 추가
- 한 일: docs/PRD.md(PRD 초안)를 저장소에 추가, PROGRESS.md의 "문서 3종" 체크박스를 완료로 변경
- 바뀐 파일: docs/PRD.md, docs/PROGRESS.md
- 확인 방법과 결과: 문서만 바뀌어 실행해서 확인할 것은 없음. PRD의 제도 내용과 수치(192학점, 이수 기준 등)를 원문과 대조하는 것은 확인 못 함. push 결과는 이 항목을 쓰는 시점에는 확인 못 함
- 결정과 이유: PRD는 받은 초안 내용을 수정하지 않고 그대로 커밋함(PRD에 이 문서를 구현 기준으로 삼는다고 적혀 있어, 바뀌는 내용은 이후 PRD와 PROGRESS.md에 함께 반영하기 위해)
- 막힌 점과 해결: 없음
- 다음 할 일: 백엔드와 프론트 뼈대 생성, 큰 틀 레이아웃 (PRD 13장 화요일 목표)

### 2026-10-27 — 저장소 초기 세팅
- 한 일: GitHub 저장소(learnershigh-credit) 생성, .gitignore 작성, docs/references 폴더 생성, CLAUDE.md와 PROGRESS.md 작성 후 첫 커밋과 push
- 바뀐 파일: CLAUDE.md, docs/PROGRESS.md, .gitignore, docs/references/.gitkeep (커밋 cb2f0d2)
- 확인 방법과 결과: push 후 origin/main에 올라간 것을 확인함. GitHub 화면에서의 확인은 아직 안 함
- 결정과 이유: 큰 틀 이름은 "학생부 관리"를 임시로 사용하고 코드에서 상수 하나로만 정의하기로 함(정식 용어가 확정되지 않았기 때문)
- 막힌 점과 해결: 없음. push 때 LF→CRLF 경고가 나왔지만 내용에는 영향 없음
- 다음 할 일: PRD 추가, 백엔드와 프론트 뼈대 생성
