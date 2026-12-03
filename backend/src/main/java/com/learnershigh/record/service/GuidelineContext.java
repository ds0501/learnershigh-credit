package com.learnershigh.record.service;

// 방향 추천에 쓰는 입력. 희망 학과가 없으면 학과 관련 값이 null, 로드맵에 과목이 없으면 designation 관련 값이 null,
// 등록 과목과 이어지지 않았거나 평가가 없으면 achievementRate가 null, 등록 과목이 아니면 riskLevel이 null
public record GuidelineContext(
		String subjectName,
		String departmentName,
		String departmentField,
		String targetUniversity,
		// CORE(핵심), RECOMMENDED(권장), UNSPECIFIED(구분없음). 희망 학과 로드맵에 과목이 없으면 null
		String designationType,
		Integer requiredUniversityCount,
		Integer totalUniversityCount,
		Double ratioPercent,
		// 학점 현황의 현재 성취율(%). 성적 업로드로 반영된 점수도 여기 들어온다
		Double achievementRate,
		// NORMAL, CAUTION, RISK, NO_DATA
		String riskLevel) {

	public GuidelineContext(
			String subjectName, String departmentName, String departmentField, String targetUniversity,
			String designationType, Integer requiredUniversityCount, Integer totalUniversityCount, Double ratioPercent) {
		this(subjectName, departmentName, departmentField, targetUniversity, designationType, requiredUniversityCount,
				totalUniversityCount, ratioPercent, null, null);
	}

	public boolean hasDepartment() {
		return departmentName != null;
	}

	public boolean inRoadmap() {
		return designationType != null;
	}

	// 희망 학과 로드맵의 핵심·권장 과목이면 true. 학과 연결을 강하게 표현할지 정하는 기준
	public boolean isKeySubject() {
		return "CORE".equals(designationType) || "RECOMMENDED".equals(designationType);
	}

	public String designationLabel() {
		if (designationType == null) {
			return null;
		}
		return switch (designationType) {
			case "CORE" -> "핵심";
			case "RECOMMENDED" -> "권장";
			default -> "지정(구분없음)";
		};
	}

}
