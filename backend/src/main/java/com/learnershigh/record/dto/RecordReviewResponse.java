package com.learnershigh.record.dto;

import java.util.List;

// 참고용 점검 안내(제출을 막지 않고, 문장을 대신 쓰지 않는다).
// improvements: 보완하면 좋은 점, strengths: 잘 쌓인 점
public record RecordReviewResponse(List<String> improvements, List<String> strengths) {
}
