import { CARD_LABEL, cardKind, DESIGNATION_BADGE, rowSummary, STAGE_STATE_LABEL, updatedDateText } from './labels';
import type { RecordDraftCard, RecordProgress } from './types';
import styles from './Records.module.css';

interface ProgressBoardProps {
  progress: RecordProgress;
  // 과목 줄을 누르면 기존 상세(4칸 작성 화면)를 연다
  onOpen: (card: RecordDraftCard) => void;
}

// 세특 진행 현황판(학기별 과목 목록을 겸한다): 한 줄에 과목명, 3단계 막대(방향 선택 → 활동 기록 → 제출), 상태 배지, 최근 수정일
export function ProgressBoard({ progress, onOpen }: ProgressBoardProps) {
  const labelOf = Object.fromEntries(progress.stages.map((stage) => [stage.key, stage.label]));

  return (
    <section className={styles.progressBoard} aria-label="세특 진행 현황">
      <div className={styles.progressHeader}>
        <h2 className={styles.progressTitle}>진행 현황</h2>
        <ol className={styles.progressLegend}>
          {progress.stages.map((stage) => (
            <li key={stage.key}>{stage.label}</li>
          ))}
        </ol>
      </div>
      <ul className={styles.progressRows}>
        {progress.items.map((item) => {
          const { card } = item;
          const kind = cardKind(card);
          const updated = updatedDateText(card.updatedAt);
          return (
            <li key={card.id ?? `course-${card.courseId}`}>
              <button
                type="button"
                className={`${styles.progressRow} ${styles[`progressRow_${kind}`] ?? ''} ${item.roadmapDesignation ? styles.progressRowRoadmap : ''}`}
                data-progress-subject={card.subjectName}
                data-card-subject={card.subjectName}
                onClick={() => onOpen(card)}
              >
                <span className={styles.progressSubject}>
                  {card.subjectName}
                  {item.roadmapDesignation && (
                    <span className={styles.roadmapBadge} title="희망 학과 로드맵 과목">
                      {DESIGNATION_BADGE[item.roadmapDesignation]}
                    </span>
                  )}
                </span>
                <span className={styles.stageBar}>
                  {item.stages.map((stage) => (
                    <span
                      key={stage.key}
                      className={`${styles.stageSegment} ${styles[`stage_${stage.state}`] ?? ''}`}
                      data-stage={stage.key}
                      data-state={stage.state}
                      title={`${labelOf[stage.key] ?? stage.key}: ${STAGE_STATE_LABEL[stage.state]}`}
                    >
                      {labelOf[stage.key] ?? stage.key}
                    </span>
                  ))}
                </span>
                <span className={styles.progressStatus}>
                  <span className={`${styles.badge} ${styles[`badge_${kind}`] ?? ''}`}>{CARD_LABEL[kind]}</span>
                  <span className={styles.cardMeta}>{rowSummary(card.status, item.stages)}</span>
                </span>
                <span className={styles.progressUpdated} title="최근 수정일">
                  {updated ? `${updated} 수정` : '아직 쓰지 않음'}
                </span>
              </button>
            </li>
          );
        })}
      </ul>
    </section>
  );
}
