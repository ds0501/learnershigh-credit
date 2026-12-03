package com.learnershigh.record.dto;

import java.util.List;

// GET /api/student/record/drafts/{id}/activities 응답.
// editable: 활동을 고르거나 고치고 "했어요"를 체크할 수 있는지(작성 중·수정 요청일 때만. 제출 후에는 보기만 한다).
// suggestions: 채택한 방향이 있을 때만 2~3개, 없거나 과거 기록이면 빈 목록. activities: 고른 활동(만든 순서)
public record RecordActivityBoardResponse(
		String draftId,
		boolean editable,
		boolean directionSelected,
		List<ActivitySuggestion> suggestions,
		List<RecordActivityResponse> activities) {
}
