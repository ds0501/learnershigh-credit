package com.learnershigh.record.dto;

import java.util.List;

// GET /api/student/record/progress?semester= 응답. 학기의 모든 과목(세특 카드)의 진행 단계.
// 단계: 방향 선택 → 활동 기록 → 제출
public record RecordProgressResponse(String semester, List<StageInfo> stages, List<Item> items) {

	// 단계 정의
	public record StageInfo(String key, String label) {
	}

	// 과목 하나의 단계 상태. state: DONE(완료), TODO(아직), SKIPPED(해당 없음, 과거 기록의 방향 선택·활동 기록)
	public record StageState(String key, String state) {
	}

	// card는 GET /drafts 목록의 카드와 같다(누르면 기존 세특 상세로 이동, card.updatedAt이 최근 수정일).
	// roadmapDesignation: 희망 학과 로드맵의 CORE(핵심) 또는 RECOMMENDED(권장). 그 밖이거나 희망 학과가 없으면 null.
	// activityCount: 고른 활동 수
	public record Item(
			RecordDraftCardResponse card,
			String roadmapDesignation,
			boolean directionSelected,
			int activityCount,
			List<StageState> stages,
			int doneCount) {
	}

}
