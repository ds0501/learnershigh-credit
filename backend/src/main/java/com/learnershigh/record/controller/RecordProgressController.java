package com.learnershigh.record.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.learnershigh.record.dto.RecordProgressResponse;
import com.learnershigh.record.service.RecordProgressService;

// 생기부 관리: 학기별 세특 진행 현황판(방향 선택 → 활동 → 기록 → 점검 → 제출)
@RestController
@RequestMapping("/api/student/record/progress")
public class RecordProgressController {

	private final RecordProgressService progressService;

	public RecordProgressController(RecordProgressService progressService) {
		this.progressService = progressService;
	}

	@GetMapping
	public RecordProgressResponse progress(@RequestParam(required = false) String semester) {
		return progressService.progress(semester);
	}

}
