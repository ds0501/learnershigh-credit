package com.learnershigh.record.dto;

import java.util.List;

// 세특 방향 1안. 완성된 세특 문장이 아니라 방향(제목, 이유, 탐구·활동 예시, 4칸에 적을 때의 포인트)만 담는다.
// basis: "왜 이 방향인지" 근거 1~3줄. 희망 학과·로드맵·성취율·이수 위험에서 규칙으로 만들며(AI 성공·실패와 관계없이 같음),
// 근거로 쓸 데이터가 하나도 없으면 빈 목록이다(화면은 reason만 보여 준다)
public record GuidelineSuggestion(String title, String reason, List<String> examples, List<String> points, List<String> basis) {

	public GuidelineSuggestion(String title, String reason, List<String> examples, List<String> points) {
		this(title, reason, examples, points, List.of());
	}

	public GuidelineSuggestion withBasis(List<String> basis) {
		return new GuidelineSuggestion(title, reason, examples, points, basis);
	}

}
