package com.learnershigh.record.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.learnershigh.record.dto.RecordReviewResponse;

// 규칙 기반 참고용 점검. "보완하면 좋은 점"과 "잘 쌓인 점"으로 나눠 안내만 한다(제출을 막지 않고 문장을 대신 쓰지 않는다)
@Component
public class RuleBasedRecordReviewer implements RecordReviewer {

	// "활동 과정"이 이보다 짧으면(공백 제외 글자 수) 너무 짧다고 안내한다
	static final int MIN_PROCESS_LENGTH = 20;

	@Override
	public RecordReviewResponse review(ReviewInput input) {
		List<String> improvements = new ArrayList<>();
		List<String> strengths = new ArrayList<>();
		List<ReviewInput.Activity> activities = input.activities() == null ? List.of() : input.activities();
		int processLength = lengthWithoutSpaces(input.process());

		// 1) 선택한 활동이 있는데 "활동 과정"이 비었거나 짧다
		if (!activities.isEmpty()) {
			if (processLength == 0) {
				improvements.add("선택한 활동이 있는데 \"활동 과정\" 칸이 비어 있어요. 무엇을 어떤 순서로 했는지 직접 적어 보세요.");
			} else if (processLength < MIN_PROCESS_LENGTH) {
				improvements.add("\"활동 과정\" 칸이 짧아요(" + MIN_PROCESS_LENGTH + "자 미만). 찾은 자료나 바꾼 방법처럼 과정을 조금 더 적어 보세요.");
			} else {
				strengths.add("\"활동 과정\" 칸에 활동한 내용이 적혀 있어요.");
			}
			long done = activities.stream().filter(ReviewInput.Activity::done).count();
			if (done > 0) {
				strengths.add("선택한 활동 " + activities.size() + "개 중 " + done + "개를 했어요.");
			}
		}

		// 2) "결과와 배운 점"이 비어 있다
		if (isBlank(input.result())) {
			improvements.add("\"결과와 배운 점\" 칸이 비어 있어요. 새로 알게 된 것이나 달라진 생각을 떠올려 보세요.");
		} else {
			strengths.add("\"결과와 배운 점\" 칸이 채워져 있어요.");
		}

		// 3) 희망 학과와 이어지는 활동이 하나도 없다(희망 학과가 있을 때만)
		if (input.departmentName() != null) {
			long linked = activities.stream().filter(ReviewInput.Activity::careerLinked).count();
			if (linked == 0) {
				improvements.add("희망 학과(" + input.departmentName() + ")와 이어지는 활동이 아직 없어요. 겹치는 관심사가 있는 활동을 하나 골라 보세요.");
			} else {
				strengths.add("희망 학과(" + input.departmentName() + ")와 이어지는 활동이 " + linked + "개 있어요.");
			}
		}
		return new RecordReviewResponse(List.copyOf(improvements), List.copyOf(strengths));
	}

	private static int lengthWithoutSpaces(String value) {
		return value == null ? 0 : value.replaceAll("\s+", "").length();
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}

}
