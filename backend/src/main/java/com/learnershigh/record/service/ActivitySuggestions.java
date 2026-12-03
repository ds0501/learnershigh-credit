package com.learnershigh.record.service;

import java.util.ArrayList;
import java.util.List;

import com.learnershigh.record.dto.ActivitySuggestion;

// "이번 학기에 할 활동" 제안 3개(규칙 기반). 입력: 채택한 방향, 과목, 희망 학과, 로드맵 지정(핵심·권장·그 외), 성취율.
// 같은 입력이면 같은 결과다. 문구 기준은 방향 3안(FallbackGuidelines)과 같다:
// 핵심·권장 과목은 학과 연결을 강하게, 그 밖(로드맵에 없음·구분없음·희망 학과 없음)은 과목 자체의 역량을 앞세우고 학과 연결은 가볍게.
// 화면에는 "로드맵·성적 기반 안내"로 보여 준다(AI가 만든 것이 아니다)
final class ActivitySuggestions {

	// 제안 키(record_activity.suggestion_key). 제안 문구가 바뀌어도 키로 이미 고른 제안인지 알아본다
	static final String KEY_DIRECTION = "direction";
	static final String KEY_MAJOR = "major";
	static final String KEY_COMPETENCY = "competency";
	static final String KEY_INTEREST = "interest";
	static final String KEY_BASICS = "basics";
	static final String KEY_SHARE = "share";

	// 이 성취율(%) 미만이면 개념 보강 활동을 제안한다(이수 기준 주의 단계와 같은 50%)
	static final double BASICS_THRESHOLD = 50.0;

	// 채택한 방향 제목을 이유 문장에 넣을 때의 최대 길이
	private static final int DIRECTION_TITLE_MAX = 40;

	private ActivitySuggestions() {
	}

	// 채택한 방향이 없으면 빈 목록(방향을 먼저 고른 과목에만 제안한다)
	static List<ActivitySuggestion> build(String directionTitle, GuidelineContext context) {
		if (directionTitle == null || directionTitle.isBlank()) {
			return List.of();
		}
		String subject = context.subjectName();
		boolean strong = context.hasDepartment() && context.isKeySubject();
		List<ActivitySuggestion> suggestions = new ArrayList<>();

		// 1) 채택한 방향을 실제 탐구로 옮기기
		suggestions.add(new ActivitySuggestion(
				KEY_DIRECTION,
				"채택한 방향에 맞춰 탐구 질문 하나 정하고 자료 2개 이상 찾기",
				"채택한 방향 \"" + shorten(directionTitle.trim()) + "\"의 첫 활동이에요. 자료를 찾으며 질문을 좁혀 가면 돼요.",
				false));

		// 2) 학과 연결: 핵심·권장 과목은 전공에 직접 적용, 그 밖은 과목 역량 중심
		if (strong) {
			String department = context.departmentName();
			suggestions.add(new ActivitySuggestion(
					KEY_MAJOR,
					subject + " 개념이 " + department + " 전공에서 쓰이는 사례 하나 찾아 직접 적용해 보기",
					department + " 공부의 바탕이 되는 과목이라 전공과 바로 이어 보면 진로가 분명하게 드러나요.",
					true));
		} else {
			suggestions.add(new ActivitySuggestion(
					KEY_COMPETENCY,
					subject + " 수업 과제 하나 골라 내가 맡은 부분과 해결 과정 정리하기",
					"이 과목에서 실제로 키운 역량(자료 해석, 표현, 협업 등)을 기록으로 남기는 활동이에요.",
					false));
		}

		// 3) 성취율이 낮으면 개념 보강, 아니면 학과 성격에 맞춘 마무리 활동
		Double rate = context.achievementRate();
		if (rate != null && rate < BASICS_THRESHOLD) {
			suggestions.add(new ActivitySuggestion(
					KEY_BASICS,
					subject + " 핵심 개념 정리 노트 만들고 틀린 문제 다시 풀어 보기",
					"현재 성취율이 " + Math.round(rate) + "%라 기본 개념을 다지는 활동을 함께 하면 좋아요.",
					false));
		} else if (context.hasDepartment() && !strong) {
			String department = context.departmentName();
			suggestions.add(new ActivitySuggestion(
					KEY_INTEREST,
					department + FallbackGuidelines.josa(department, "과", "와") + " 겹치는 관심사가 있으면 관련 자료 하나 가볍게 읽어 보기",
					"학과와 억지로 잇기보다 겹치는 관심사만 가볍게 이어 보는 활동이에요.",
					true));
		} else {
			suggestions.add(new ActivitySuggestion(
					KEY_SHARE,
					"탐구한 내용을 수업 발표나 짧은 보고서로 정리해 보기",
					"활동한 사실이 결과물로 남아 4칸의 \"활동 과정\"과 \"결과와 배운 점\"을 쓰기 쉬워져요.",
					false));
		}
		return List.copyOf(suggestions);
	}

	private static String shorten(String title) {
		return title.length() <= DIRECTION_TITLE_MAX ? title : title.substring(0, DIRECTION_TITLE_MAX) + "…";
	}

}
