package com.learnershigh.record.service;

import java.util.List;

import com.learnershigh.record.dto.GuidelineSuggestion;

// AI 키가 없거나 호출이 실패했을 때의 고정 안내 3안. 완성된 세특 문장이 아니라 방향만 담는다.
// 로드맵 지정 여부(핵심·권장, 대학 수)는 근거 블록(GuidelineBasis)에서만 보여 주고, 여기 이유 문장에서는 반복하지 않는다.
// 희망 학과의 핵심·권장 과목이면 학과 연결을 강하게, 그 밖(로드맵에 없음·구분없음·희망 학과 없음)은 과목 자체의 역량을 앞세운다
final class FallbackGuidelines {

	private FallbackGuidelines() {
	}

	static List<GuidelineSuggestion> build(GuidelineContext context) {
		return List.of(deepConcept(context), context.hasDepartment() && context.isKeySubject() ? majorLink(context) : subjectCompetency(context),
				reviewActivity());
	}

	// 1안: 핵심 개념 하나를 깊게
	private static GuidelineSuggestion deepConcept(GuidelineContext context) {
		String subject = context.subjectName();
		String reason;
		if (!context.hasDepartment()) {
			reason = "희망 학과가 아직 없어 과목 자체에 집중했어요. 수업에서 가장 궁금했던 개념 하나를 교과서 밖까지 확장해 보는 방향이에요.";
		} else if (context.isKeySubject()) {
			reason = context.departmentName() + " 공부의 바탕이 되는 과목이라, 가장 궁금했던 개념 하나를 교과서 밖까지 확장하면 전공 기초 역량이 분명하게 드러나요.";
		} else {
			reason = "수업에서 가장 궁금했던 개념 하나를 교과서 밖까지 확장해, " + subject + "에서 키운 탐구 역량을 기록으로 남기는 방향이에요.";
		}
		return new GuidelineSuggestion(
				subject + " 핵심 개념 하나를 깊게 파고들기",
				reason,
				List.of("수업 개념 하나를 골라 관련 책·자료로 넓혀 보기", "그 개념이 실제로 쓰이는 사례 찾아 정리하기"),
				List.of("탐구 동기: 그 개념이 왜 궁금했는지 수업 장면을 떠올려 보기", "활동 과정: 어떤 자료를 어떤 순서로 찾았는지 기록해 두기"));
	}

	// 2안(핵심·권장 과목): 학과 전공 문제에 직접 적용
	private static GuidelineSuggestion majorLink(GuidelineContext context) {
		String subject = context.subjectName();
		String department = context.departmentName();
		return new GuidelineSuggestion(
				subject + " 내용을 " + department + " 전공 문제에 적용해 보기",
				department + "에서 직접 쓰이는 내용이라, 전공 문제에 적용해 보면 진로와 과목이 함께 분명하게 드러나요.",
				List.of(department + " 분야에서 " + subject + " 내용이 필요한 문제 찾아 직접 풀어 보기", "전공 입문서나 기사에서 이 과목 개념이 쓰인 부분 찾아 정리하기"),
				List.of("결과와 배운 점: 적용해 보며 새로 알게 된 것과 아직 남은 질문을 나눠 보기",
						"진로 연결: " + department + "에서 이 지식이 쓰이는 장면 하나로 좁혀 구체적으로 적어 보기"));
	}

	// 2안(로드맵에 없는 과목·희망 학과 없음): 과목 자체의 역량을 기록으로. 학과 연결은 겹치는 관심사만 가볍게
	private static GuidelineSuggestion subjectCompetency(GuidelineContext context) {
		String subject = context.subjectName();
		String careerPoint = context.hasDepartment()
				? "진로 연결: " + context.departmentName() + josa(context.departmentName(), "과", "와") + " 겹치는 관심사가 있으면 한 줄로 가볍게 덧붙이기"
				: "진로 연결: 관심 있는 분야와 겹치는 점이 있으면 한 줄로 가볍게 덧붙이기";
		return new GuidelineSuggestion(
				subject + "에서 키운 역량을 구체적으로 남기기",
				"이 과목에서 실제로 키운 역량(자료 해석, 표현, 협업 등)을 분명하게 남기는 방향이에요."
						+ (context.hasDepartment() ? " 진로와는 겹치는 관심사만 가볍게 이어 보세요." : " 희망 학과를 정하면 학과에 맞춘 방향을 받을 수 있어요."),
				List.of("가장 공들였거나 어려웠던 과제 하나 골라 과정 정리하기", "이 과목에서 길러진 능력 하나(자료 해석, 글쓰기, 토론 등)로 좁혀 보기"),
				List.of("결과와 배운 점: 이 과목을 하며 새로 할 수 있게 된 것 적어 보기", careerPoint));
	}

	// 3안: 이미 한 수업 활동에서 출발
	private static GuidelineSuggestion reviewActivity() {
		return new GuidelineSuggestion(
				"수업 활동을 과정 중심으로 돌아보기",
				"이미 한 수행평가나 수업 활동에서 출발하면 사실에 근거한 기록이 돼요.",
				List.of("발표·실험·보고서 등 실제로 한 수행평가 돌아보기", "모둠 활동에서 맡은 역할과 해결한 문제 정리하기"),
				List.of("활동 과정: 시도했다가 바꾼 방법이 있다면 그 이유 떠올려 보기", "결과와 배운 점: 활동 전후로 달라진 생각 적어 보기"));
	}

	// 받침 유무로 조사를 고른다(을/를, 과/와). 마지막 글자를 읽는 소리로 판단하고, 판단할 수 없으면 "을(를)"처럼 둘 다 쓴다.
	// 끝의 공백·닫는 괄호는 건너뛴다(예: "생명과학(심화)"는 "화"로 판단)
	static String josa(String word, String withFinal, String withoutFinal) {
		Boolean hasFinal = endsWithFinalConsonant(word);
		if (hasFinal == null) {
			return withFinal + "(" + withoutFinal + ")";
		}
		return hasFinal ? withFinal : withoutFinal;
	}

	// 숫자를 한글로 읽을 때 받침이 있는 것: 0(영) 1(일) 3(삼) 6(육) 7(칠) 8(팔). 없는 것: 2(이) 4(사) 5(오) 9(구)
	private static final String DIGITS_WITH_FINAL = "013678";
	// 로마 숫자 Ⅰ~Ⅹ(과목명 "영어Ⅰ" 등): 일 이 삼 사 오 육 칠 팔 구 십
	private static final String ROMAN_NUMERALS = "ⅠⅡⅢⅣⅤⅥⅦⅧⅨⅩ";
	private static final boolean[] ROMAN_HAS_FINAL = { true, false, true, false, false, true, true, true, false, true };
	// 영문자를 알파벳 이름으로 읽을 때 받침이 있는 것: L(엘) M(엠) N(엔) R(알). 나머지(A 에이, I 아이 등)는 받침 없음
	private static final String LETTERS_WITH_FINAL = "LMNR";

	// 받침이 있으면 true, 없으면 false, 판단할 수 없으면 null
	static Boolean endsWithFinalConsonant(String word) {
		if (word == null) {
			return null;
		}
		int index = word.length() - 1;
		while (index >= 0 && (Character.isWhitespace(word.charAt(index)) || ")]}）".indexOf(word.charAt(index)) >= 0)) {
			index--;
		}
		if (index < 0) {
			return null;
		}
		char last = word.charAt(index);
		if (last >= 0xAC00 && last <= 0xD7A3) {
			return (last - 0xAC00) % 28 != 0;
		}
		if (last >= '0' && last <= '9') {
			return DIGITS_WITH_FINAL.indexOf(last) >= 0;
		}
		int roman = ROMAN_NUMERALS.indexOf(last);
		if (roman >= 0) {
			return ROMAN_HAS_FINAL[roman];
		}
		if ((last >= 'A' && last <= 'Z') || (last >= 'a' && last <= 'z')) {
			return LETTERS_WITH_FINAL.indexOf(Character.toUpperCase(last)) >= 0;
		}
		return null;
	}

}
