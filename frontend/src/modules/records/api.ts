import { apiGet, apiRequest } from '../../api/client';
import type {
  CreateRecordDraftInput,
  DraftContent,
  GuidelineSuggestions,
  RecordActivity,
  RecordActivityBoard,
  RecordDraft,
  RecordDraftList,
  RecordProgress,
  RecordReview,
} from './types';

// mock 없이 항상 실제 백엔드로 보낸다
const BASE = '/student/record/drafts';

export function getDrafts(semester: string) {
  return apiGet<RecordDraftList>(BASE, { semester }, true);
}

// 학기별 세특 진행 현황판
export function getProgress(semester: string) {
  return apiGet<RecordProgress>('/student/record/progress', { semester }, true);
}

export function getDraft(draftId: string) {
  return apiGet<RecordDraft>(`${BASE}/${encodeURIComponent(draftId)}`, {}, true);
}

export function createDraft(input: CreateRecordDraftInput) {
  return apiRequest<RecordDraft>('POST', BASE, { body: input, forceReal: true });
}

export function saveDraft(draftId: string, content: DraftContent) {
  return apiRequest<RecordDraft>('PUT', `${BASE}/${encodeURIComponent(draftId)}`, { body: content, forceReal: true });
}

export function submitDraft(draftId: string) {
  return apiRequest<RecordDraft>('POST', `${BASE}/${encodeURIComponent(draftId)}/submit`, { forceReal: true });
}

// 방향 추천(3안): 이미 있는 초안
export function suggestGuidelinesForDraft(draftId: string) {
  return apiRequest<GuidelineSuggestions>('POST', `${BASE}/${encodeURIComponent(draftId)}/guidelines`, { forceReal: true });
}

// 방향 추천(3안): 초안이 아직 없는 카드. DB에는 아무것도 만들지 않는다
export function suggestGuidelinesForSubject(input: { semester: string; subjectName: string; courseId: string | null }) {
  return apiRequest<GuidelineSuggestions>('POST', '/student/record/guidelines', { body: input, forceReal: true });
}

// 채택한 방향 저장(4칸은 그대로)
export function adoptGuideline(draftId: string, guideline: { title: string; detail: string | null }) {
  return apiRequest<RecordDraft>('PUT', `${BASE}/${encodeURIComponent(draftId)}/guideline`, { body: guideline, forceReal: true });
}

// 제출 취소: SUBMITTED → DRAFT
export function withdrawDraft(draftId: string) {
  return apiRequest<RecordDraft>('POST', `${BASE}/${encodeURIComponent(draftId)}/withdraw`, { forceReal: true });
}

// 활동 체크리스트: 제안과 고른 활동
export function getActivities(draftId: string) {
  return apiGet<RecordActivityBoard>(`${BASE}/${encodeURIComponent(draftId)}/activities`, {}, true);
}

// 제안 고르기({ suggestionKey }) 또는 직접 추가({ title, careerLinked })
export function addActivity(draftId: string, input: { suggestionKey?: string; title?: string; careerLinked?: boolean }) {
  return apiRequest<RecordActivity>('POST', `${BASE}/${encodeURIComponent(draftId)}/activities`, { body: input, forceReal: true });
}

export function editActivity(draftId: string, activityId: string, input: { title: string; careerLinked: boolean }) {
  return apiRequest<RecordActivity>('PUT', `${BASE}/${encodeURIComponent(draftId)}/activities/${encodeURIComponent(activityId)}`, {
    body: input,
    forceReal: true,
  });
}

// "했어요" 체크(true면 오늘 날짜 저장, false면 지움)
export function markActivityDone(draftId: string, activityId: string, done: boolean) {
  return apiRequest<RecordActivity>('PUT', `${BASE}/${encodeURIComponent(draftId)}/activities/${encodeURIComponent(activityId)}/done`, {
    body: { done },
    forceReal: true,
  });
}

export function deleteActivity(draftId: string, activityId: string) {
  return apiRequest<void>('DELETE', `${BASE}/${encodeURIComponent(draftId)}/activities/${encodeURIComponent(activityId)}`, {
    forceReal: true,
  });
}

// 참고용 점검. content를 주면 화면의 아직 저장하지 않은 값으로 점검한다
export function reviewDraft(draftId: string, content?: { process: string; result: string }) {
  return apiRequest<RecordReview>('POST', `${BASE}/${encodeURIComponent(draftId)}/review`, { body: content, forceReal: true });
}
