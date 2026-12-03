package com.learnershigh.record.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.learnershigh.record.dto.ActivityDoneRequest;
import com.learnershigh.record.dto.RecordActivityBoardResponse;
import com.learnershigh.record.dto.RecordActivityRequest;
import com.learnershigh.record.dto.RecordActivityResponse;
import com.learnershigh.record.dto.RecordReviewRequest;
import com.learnershigh.record.dto.RecordReviewResponse;
import com.learnershigh.record.service.RecordActivityService;

// 생기부 관리: 세특 활동 체크리스트와 참고용 점검
@RestController
@RequestMapping("/api/student/record/drafts/{draftId}")
public class RecordActivityController {

	private final RecordActivityService activityService;

	public RecordActivityController(RecordActivityService activityService) {
		this.activityService = activityService;
	}

	@GetMapping("/activities")
	public RecordActivityBoardResponse board(@PathVariable String draftId) {
		return activityService.board(draftId);
	}

	@PostMapping("/activities")
	@ResponseStatus(HttpStatus.CREATED)
	public RecordActivityResponse add(@PathVariable String draftId, @RequestBody(required = false) RecordActivityRequest request) {
		return activityService.add(draftId, request);
	}

	@PutMapping("/activities/{activityId}")
	public RecordActivityResponse edit(
			@PathVariable String draftId, @PathVariable String activityId, @RequestBody(required = false) RecordActivityRequest request) {
		return activityService.edit(draftId, activityId, request);
	}

	@PutMapping("/activities/{activityId}/done")
	public RecordActivityResponse markDone(
			@PathVariable String draftId, @PathVariable String activityId, @RequestBody(required = false) ActivityDoneRequest request) {
		return activityService.markDone(draftId, activityId, request);
	}

	@DeleteMapping("/activities/{activityId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable String draftId, @PathVariable String activityId) {
		activityService.delete(draftId, activityId);
	}

	// 참고용 점검(저장하지 않음). 본문 없이 보내면 저장된 4칸으로 점검한다
	@PostMapping("/review")
	public RecordReviewResponse review(@PathVariable String draftId, @RequestBody(required = false) RecordReviewRequest request) {
		return activityService.review(draftId, request);
	}

}
