package com.learnershigh.record.service;

import java.util.ArrayList;
import java.util.List;

// 방향 3안에 붙이는 "왜 이 방향인지" 근거(규칙 기반, 1~3줄). AI 호출 결과와 관계없이 같은 근거를 붙인다.
// 데이터가 없는 항목은 빼고, 하나도 없으면 빈 목록(화면은 안의 기존 이유 문구만 보여 준다)
final class GuidelineBasis {

	private GuidelineBasis() {
	}

	static List<String> build(GuidelineContext context) {
		List<String> lines = new ArrayList<>();
		String subject = context.subjectName();

		// 1) 희망 학과와 로드맵 지정
		if (context.hasDepartment()) {
			if (context.inRoadmap() && !"UNSPECIFIED".equals(context.designationType())) {
				lines.add("희망 학과 " + context.departmentName() + "의 " + context.designationLabel() + " 과목이에요"
						+ countText(context) + ".");
			} else if (context.inRoadmap()) {
				lines.add("희망 학과 " + context.departmentName() + " 로드맵에 있는 과목이에요" + countText(context) + ".");
			} else {
				lines.add("희망 학과는 " + context.departmentName() + "이고, " + subject
						+ FallbackGuidelines.josa(subject, "은", "는") + " 학과 로드맵에 없는 과목이에요.");
			}
		}

		// 2) 성취율 (학점 현황 평가 점수, 성적 업로드로 반영된 점수 포함)
		if (context.achievementRate() != null) {
			lines.add("현재 성취율은 " + Math.round(context.achievementRate()) + "%예요.");
		}

		// 3) 이수 위험 여부 (주의·이수 위험일 때만)
		if ("RISK".equals(context.riskLevel())) {
			lines.add("지금은 이수 위험 단계라 기본 개념을 다지는 활동이 함께 필요해요.");
		} else if ("CAUTION".equals(context.riskLevel())) {
			lines.add("지금은 주의 단계(성취율 40~50%)라 개념을 다지는 활동도 함께 챙기면 좋아요.");
		}
		return List.copyOf(lines);
	}

	private static String countText(GuidelineContext context) {
		if (context.totalUniversityCount() == null || context.requiredUniversityCount() == null) {
			return "";
		}
		return "(조사 대학 " + context.totalUniversityCount() + "곳 중 " + context.requiredUniversityCount() + "곳 지정)";
	}

}
