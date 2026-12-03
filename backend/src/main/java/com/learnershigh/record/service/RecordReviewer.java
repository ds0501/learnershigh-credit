package com.learnershigh.record.service;

import com.learnershigh.record.dto.RecordReviewResponse;

// 세특 참고용 점검. 지금은 규칙 기반 구현(RuleBasedRecordReviewer)만 있고, 나중에 AI 구현체로 바꿀 수 있다(GuidelineAiClient와 같은 방식).
// 구현체는 제출을 막는 판단을 하지 않고, 학생 대신 문장을 쓰지 않는다
public interface RecordReviewer {

	RecordReviewResponse review(ReviewInput input);

}
