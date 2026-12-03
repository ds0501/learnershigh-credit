// 생기부 관리 세특 API 모양. 기준: backend RecordDraftResponse/RecordDraftCardResponse, docs/api-contract.md 8장

export type DraftStatus = 'DRAFT' | 'SUBMITTED' | 'REVISION_REQUESTED' | 'CONFIRMED';
export type DraftSource = 'NEW' | 'PAST';

// 학기별 목록의 카드. 초안이 없는 등록 과목은 id·source·updatedAt이 null이고 status가 NONE
export interface RecordDraftCard {
  id: string | null;
  // '학년-학기' (예: '1-2')
  semester: string;
  subjectName: string;
  courseId: string | null;
  source: DraftSource | null;
  status: DraftStatus | 'NONE';
  updatedAt: string | null;
}

// GET /api/student/record/drafts?semester=
export interface RecordDraftList {
  semester: string;
  items: RecordDraftCard[];
}

// 세특 4칸과 가이드라인
export interface DraftContent {
  motive: string;
  process: string;
  result: string;
  careerLink: string;
  guidelineTitle: string | null;
  guidelineDetail: string | null;
}

// GET·PUT /drafts/{id}, POST /drafts, POST /drafts/{id}/submit 응답
export interface RecordDraft extends DraftContent {
  id: string;
  semester: string;
  subjectName: string;
  courseId: string | null;
  source: DraftSource;
  status: DraftStatus;
  teacherComment: string | null;
  submittedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

// 세특 방향 1안. 완성된 세특 문장이 아니라 방향만 담는다
export interface GuidelineSuggestion {
  title: string;
  reason: string;
  // 탐구·활동 예시 2~3개
  examples: string[];
  // 4칸에 적을 때의 포인트 2~3개
  points: string[];
  // 왜 이 방향인지 근거 0~3줄(희망 학과·로드맵·성취율·이수 위험, 규칙 기반). 비어 있으면 reason만 보여 준다
  basis: string[];
}

// 세특 진행 단계: 방향 선택 → 활동 기록 → 제출
export type ProgressStageKey = 'DIRECTION' | 'ACTIVITY_RECORD' | 'SUBMIT';
// DONE 완료, TODO 아직, SKIPPED 해당 없음(과거 기록의 방향 선택·활동 기록)
export type ProgressStageState = 'DONE' | 'TODO' | 'SKIPPED';

// GET /api/student/record/progress?semester=
export interface RecordProgress {
  semester: string;
  stages: { key: ProgressStageKey; label: string }[];
  items: RecordProgressItem[];
}

export interface RecordProgressItem {
  // GET /drafts 목록의 카드와 같다(updatedAt이 최근 수정일)
  card: RecordDraftCard;
  // 희망 학과 로드맵의 핵심(CORE)·권장(RECOMMENDED). 그 밖은 null
  roadmapDesignation: 'CORE' | 'RECOMMENDED' | null;
  directionSelected: boolean;
  activityCount: number;
  stages: { key: ProgressStageKey; state: ProgressStageState }[];
  doneCount: number;
}

// "이번 학기에 할 활동" 제안(규칙 기반, 로드맵·성적 기반 안내)
export interface ActivitySuggestion {
  key: string;
  title: string;
  reason: string;
  // 희망 학과와 이어지는 활동인지
  careerLinked: boolean;
}

// 학생이 고른 활동(체크리스트 한 줄)
export interface RecordActivity {
  id: string;
  title: string;
  source: 'SUGGESTED' | 'CUSTOM';
  suggestionKey: string | null;
  careerLinked: boolean;
  done: boolean;
  // "했어요"를 체크한 날짜 YYYY-MM-DD
  doneOn: string | null;
}

// GET /drafts/{id}/activities
export interface RecordActivityBoard {
  draftId: string;
  // 작성 중·수정 요청일 때만 true. 제출 후에는 보기만 한다
  editable: boolean;
  directionSelected: boolean;
  suggestions: ActivitySuggestion[];
  activities: RecordActivity[];
}

// POST /drafts/{id}/review 응답(참고용, 제출을 막지 않는다)
export interface RecordReview {
  // 보완하면 좋은 점
  improvements: string[];
  // 잘 쌓인 점
  strengths: string[];
}

// POST /drafts/{id}/guidelines, POST /api/student/record/guidelines 응답(항상 3안)
export interface GuidelineSuggestions {
  // AI | FALLBACK. 화면에는 표시하지 않는다
  generatedBy: string;
  suggestions: GuidelineSuggestion[];
}

// POST /drafts 요청 본문
export interface CreateRecordDraftInput extends DraftContent {
  semester: string;
  subjectName: string;
  courseId: string | null;
  source: DraftSource;
}
