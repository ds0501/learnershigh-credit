package com.learnershigh.record.service;

import java.util.List;

// 참고용 점검의 입력. departmentName은 희망 학과가 없으면 null. process·result는 점검할 4칸 내용(저장된 값 또는 화면의 값)
public record ReviewInput(
		String subjectName,
		String departmentName,
		List<Activity> activities,
		String process,
		String result) {

	public record Activity(String title, boolean careerLinked, boolean done) {
	}

}
