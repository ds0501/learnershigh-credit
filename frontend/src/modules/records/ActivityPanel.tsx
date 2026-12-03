import { useState } from 'react';

import { ApiError } from '../../api/errors';
import { useAsync } from '../../api/useAsync';
import { addActivity, deleteActivity, editActivity, getActivities, markActivityDone, reviewDraft } from './api';
import { BASIS_LABEL } from './labels';
import type { RecordActivity, RecordDraft, RecordReview } from './types';
import styles from './Records.module.css';

interface ActivityPanelProps {
  // 초안이 아직 없으면 null(방향을 채택하거나 한 번 저장하면 생긴다)
  draft: RecordDraft | null;
}

// 활동 체크리스트: 로드맵·성적 기반 활동 제안을 고르거나 직접 추가하고, 한 활동에 "했어요"를 체크한다.
// 활동 내용은 아래 4칸에 쓴다(한 줄 기록은 따로 두지 않는다). 제출 후에는 보기만 한다
export function ActivityPanel({ draft }: ActivityPanelProps) {
  if (!draft) {
    return (
      <section className={styles.activityPanel} aria-label="이번 학기 활동">
        <h2 className={styles.activityTitle}>이번 학기 활동</h2>
        <p className={styles.note}>방향을 채택하거나 4칸을 한 번 저장하면 활동을 고를 수 있어요.</p>
      </section>
    );
  }
  // 방향을 새로 채택하면 제안이 바뀌므로 다시 불러온다
  return <ActivityChecklist key={`${draft.id}:${draft.guidelineTitle ?? ''}`} draft={draft} />;
}

function ActivityChecklist({ draft }: { draft: RecordDraft }) {
  const board = useAsync(`record-activities-${draft.id}`, () => getActivities(draft.id));
  // 활동을 바꿀 때마다 점검 안내도 다시 불러온다(저장된 4칸 기준)
  const [version, setVersion] = useState(0);
  const review = useAsync(`record-review-${draft.id}-${draft.updatedAt}-${version}`, () => reviewDraft(draft.id));
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [newTitle, setNewTitle] = useState('');
  const [newLinked, setNewLinked] = useState(false);
  const [editing, setEditing] = useState<{ id: string; title: string; careerLinked: boolean } | null>(null);

  const run = async (action: () => Promise<unknown>) => {
    setBusy(true);
    setError(null);
    try {
      await action();
      board.reload();
      setVersion((value) => value + 1);
      return true;
    } catch (caught) {
      setError(caught instanceof ApiError ? caught.message : '활동을 저장하지 못했습니다. 잠시 후 다시 시도하세요.');
      return false;
    } finally {
      setBusy(false);
    }
  };

  if (board.state.status === 'loading') {
    return (
      <section className={styles.activityPanel} aria-label="이번 학기 활동">
        <h2 className={styles.activityTitle}>이번 학기 활동</h2>
        <p className={styles.note}>불러오는 중입니다...</p>
      </section>
    );
  }
  if (board.state.status === 'error') {
    return (
      <section className={styles.activityPanel} aria-label="이번 학기 활동">
        <h2 className={styles.activityTitle}>이번 학기 활동</h2>
        <p className={styles.error} role="alert">
          활동을 불러오지 못했습니다.{' '}
          <button type="button" className={styles.linkButton} onClick={board.reload}>
            다시 시도
          </button>
        </p>
      </section>
    );
  }

  const { editable, directionSelected, suggestions, activities } = board.state.data;
  const chosenByKey = new Map(activities.filter((item) => item.suggestionKey).map((item) => [item.suggestionKey as string, item]));

  const toggleSuggestion = (key: string) => {
    const chosen = chosenByKey.get(key);
    return run(() => (chosen ? deleteActivity(draft.id, chosen.id) : addActivity(draft.id, { suggestionKey: key })));
  };

  const addCustom = async () => {
    if (newTitle.trim() === '') {
      setError('활동 내용을 입력하세요.');
      return;
    }
    if (await run(() => addActivity(draft.id, { title: newTitle, careerLinked: newLinked }))) {
      setNewTitle('');
      setNewLinked(false);
    }
  };

  const saveEdit = async () => {
    if (!editing) return;
    if (editing.title.trim() === '') {
      setError('활동 내용을 입력하세요.');
      return;
    }
    if (await run(() => editActivity(draft.id, editing.id, { title: editing.title, careerLinked: editing.careerLinked }))) {
      setEditing(null);
    }
  };

  const doneCount = activities.filter((item) => item.done).length;

  return (
    <section className={styles.activityPanel} aria-label="이번 학기 활동" data-testid="activity-panel">
      <div className={styles.activityHeader}>
        <h2 className={styles.activityTitle}>이번 학기 활동</h2>
        {activities.length > 0 && (
          <span className={styles.cardMeta}>
            {activities.length}개 중 {doneCount}개 했어요
          </span>
        )}
      </div>
      <p className={styles.note}>
        {editable
          ? '할 활동을 고르고, 한 활동에는 "했어요"를 체크하세요. 활동 내용은 아래 4칸에 적어요. 체크하지 않아도 저장·제출할 수 있어요.'
          : '제출한 세특이라 보기만 할 수 있어요. 고치려면 제출을 취소하세요.'}
      </p>

      {editable && suggestions.length > 0 && (
        <div className={styles.activitySuggestions} data-testid="activity-suggestions">
          <span className={styles.suggestionLabel}>{BASIS_LABEL}: 이번 학기에 할 활동</span>
          <ul className={styles.activityList}>
            {suggestions.map((suggestion) => {
              const chosen = chosenByKey.has(suggestion.key);
              return (
                <li key={suggestion.key}>
                  {/* 체크하면 아래 "고른 활동"에 추가, 체크를 풀면 거기서 빠진다 */}
                  <label className={chosen ? `${styles.suggestionRow} ${styles.suggestionRowChosen}` : styles.suggestionRow}>
                    <span className={styles.checkControl}>
                      <input
                        type="checkbox"
                        checked={chosen}
                        disabled={busy}
                        data-suggestion-key={suggestion.key}
                        onChange={() => toggleSuggestion(suggestion.key)}
                      />
                      <span className={chosen ? styles.pickChosen : styles.pickLabel}>{chosen ? '고름' : '고르기'}</span>
                    </span>
                    <span className={styles.suggestionBody}>
                      <span className={styles.activityName}>{suggestion.title}</span>
                      {suggestion.careerLinked && <span className={styles.linkTag}>학과 연결</span>}
                      <span className={styles.activityReason}>{suggestion.reason}</span>
                    </span>
                  </label>
                </li>
              );
            })}
          </ul>
        </div>
      )}
      {editable && !directionSelected && (
        <p className={styles.note}>방향을 채택하면 {BASIS_LABEL}에 따른 활동 제안이 보여요. 직접 추가할 수도 있어요.</p>
      )}

      {activities.length > 0 ? (
        <ul className={styles.activityList} aria-label="고른 활동">
          {activities.map((activity) => (
            <li key={activity.id} className={styles.activityItem} data-activity-id={activity.id}>
              {editing?.id === activity.id ? (
                <div className={styles.activityEdit}>
                  <input
                    className={styles.input}
                    aria-label="활동 내용"
                    maxLength={200}
                    value={editing.title}
                    onChange={(event) => setEditing({ ...editing, title: event.target.value })}
                  />
                  <label className={styles.activityCheck}>
                    <input
                      type="checkbox"
                      checked={editing.careerLinked}
                      onChange={(event) => setEditing({ ...editing, careerLinked: event.target.checked })}
                    />
                    희망 학과와 이어지는 활동
                  </label>
                  <button type="button" className={styles.primaryButton} disabled={busy} onClick={saveEdit}>
                    저장
                  </button>
                  <button type="button" className={styles.secondaryButton} disabled={busy} onClick={() => setEditing(null)}>
                    취소
                  </button>
                </div>
              ) : (
                <ActivityRow
                  activity={activity}
                  editable={editable}
                  busy={busy}
                  onDone={(done) => run(() => markActivityDone(draft.id, activity.id, done))}
                  onEdit={() => setEditing({ id: activity.id, title: activity.title, careerLinked: activity.careerLinked })}
                  onDelete={() => run(() => deleteActivity(draft.id, activity.id))}
                />
              )}
            </li>
          ))}
        </ul>
      ) : (
        <p className={styles.cardMeta}>아직 고른 활동이 없어요.</p>
      )}

      {editable && (
        <div className={styles.activityAdd}>
          <input
            className={styles.input}
            aria-label="직접 추가할 활동"
            placeholder="직접 할 활동 추가 (예: 정렬 알고리즘 실행 시간 비교하기)"
            maxLength={200}
            value={newTitle}
            onChange={(event) => setNewTitle(event.target.value)}
          />
          <label className={styles.activityCheck}>
            <input type="checkbox" checked={newLinked} onChange={(event) => setNewLinked(event.target.checked)} />
            희망 학과와 이어지는 활동
          </label>
          <button type="button" className={styles.secondaryButton} data-action="add-activity" disabled={busy} onClick={addCustom}>
            추가
          </button>
        </div>
      )}

      {error && (
        <p className={styles.error} role="alert">
          {error}
        </p>
      )}

      {review.state.status === 'success' && (
        <ReviewNotes review={review.state.data} caption="참고용 점검 (저장된 4칸 기준, 제출은 막지 않아요)" />
      )}
    </section>
  );
}

interface ActivityRowProps {
  activity: RecordActivity;
  editable: boolean;
  busy: boolean;
  onDone: (done: boolean) => void;
  onEdit: () => void;
  onDelete: () => void;
}

function ActivityRow({ activity, editable, busy, onDone, onEdit, onDelete }: ActivityRowProps) {
  return (
    // 줄바꿈 허용: [했어요 체크] [활동 내용] [학과 연결·날짜] [수정·삭제] 순서로 자리가 모자라면 다음 줄로 넘어간다
    <div className={styles.activityRow}>
      <label className={styles.checkControl}>
        <input
          type="checkbox"
          checked={activity.done}
          disabled={!editable || busy}
          data-action="toggle-done"
          onChange={(event) => onDone(event.target.checked)}
        />
        <span className={activity.done ? styles.pickChosen : styles.pickLabel}>했어요</span>
      </label>
      <span className={activity.done ? `${styles.activityName} ${styles.activityRowTitle} ${styles.activityDone}` : `${styles.activityName} ${styles.activityRowTitle}`}>
        {activity.title}
      </span>
      <span className={styles.activityMeta}>
        {activity.careerLinked && <span className={styles.linkTag}>학과 연결</span>}
        <span data-testid="done-state">{activity.done && activity.doneOn ? activity.doneOn : '아직 안 했어요'}</span>
      </span>
      {editable && (
        <span className={styles.activityButtons}>
          <button type="button" className={styles.linkButton} disabled={busy} onClick={onEdit}>
            수정
          </button>
          <button type="button" className={styles.linkButton} disabled={busy} data-action="delete-activity" onClick={onDelete}>
            삭제
          </button>
        </span>
      )}
    </div>
  );
}

// 참고용 점검 안내: "보완하면 좋은 점"과 "잘 쌓인 점"
export function ReviewNotes({ review, caption }: { review: RecordReview; caption: string }) {
  if (review.improvements.length === 0 && review.strengths.length === 0) return null;
  return (
    <div className={styles.review} data-testid="review-notes">
      <span className={styles.cardMeta}>{caption}</span>
      {review.improvements.length > 0 && (
        <div>
          <span className={styles.reviewLabelImprove}>보완하면 좋은 점</span>
          <ul className={styles.suggestionList}>
            {review.improvements.map((line) => (
              <li key={line}>{line}</li>
            ))}
          </ul>
        </div>
      )}
      {review.strengths.length > 0 && (
        <div>
          <span className={styles.reviewLabelStrength}>잘 쌓인 점</span>
          <ul className={styles.suggestionList}>
            {review.strengths.map((line) => (
              <li key={line}>{line}</li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}
