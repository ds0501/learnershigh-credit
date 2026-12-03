-- 생기부 관리: 세특 초안(record_draft)마다 학생이 이번 학기에 하기로 고른 활동 체크리스트.
-- 제안(SUGGESTED)을 고른 것은 suggestion_key로 어떤 제안인지 남기고, 직접 추가(CUSTOM)한 것은 NULL이다.
-- career_linked: 희망 학과와 이어지는 활동인지(제안은 규칙으로 정하고, 직접 추가한 활동은 학생이 고른다).
-- done/done_on: "했어요" 체크 여부와 체크한 날짜. 체크를 풀면 done_on은 NULL.
-- 활동 내용의 기록은 record_draft의 4칸에 쓰고, 여기에는 한 줄 기록을 두지 않는다.
-- 초안을 지우면 활동도 함께 지운다.

CREATE TABLE record_activity (
    id              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    draft_id        BIGINT UNSIGNED NOT NULL,
    title           VARCHAR(200)    NOT NULL,
    source          VARCHAR(10)     NOT NULL,
    suggestion_key  VARCHAR(30)     NULL,
    career_linked   BOOLEAN         NOT NULL DEFAULT FALSE,
    done            BOOLEAN         NOT NULL DEFAULT FALSE,
    done_on         DATE            NULL,
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_record_activity_draft
        FOREIGN KEY (draft_id) REFERENCES record_draft (id) ON DELETE CASCADE,
    CONSTRAINT uq_record_activity_suggestion UNIQUE (draft_id, suggestion_key),
    CONSTRAINT chk_record_activity_source CHECK (source IN ('SUGGESTED', 'CUSTOM')),
    CONSTRAINT chk_record_activity_suggestion CHECK ((source = 'SUGGESTED') = (suggestion_key IS NOT NULL)),
    CONSTRAINT chk_record_activity_done_on CHECK (done = TRUE OR done_on IS NULL),
    INDEX idx_record_activity_draft (draft_id)
) DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
