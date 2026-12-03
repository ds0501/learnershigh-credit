package com.learnershigh.record.dto;

import java.time.LocalDate;

import com.learnershigh.record.entity.RecordActivity;

// 학생이 고른 활동 한 줄. doneOn은 "했어요"를 체크한 날짜(YYYY-MM-DD), 체크하지 않았으면 null
public record RecordActivityResponse(
		String id,
		String title,
		String source,
		String suggestionKey,
		boolean careerLinked,
		boolean done,
		LocalDate doneOn) {

	public static RecordActivityResponse from(RecordActivity activity) {
		return new RecordActivityResponse(
				String.valueOf(activity.getId()),
				activity.getTitle(),
				activity.getSource().name(),
				activity.getSuggestionKey(),
				activity.isCareerLinked(),
				activity.isDone(),
				activity.getDoneOn());
	}

}
