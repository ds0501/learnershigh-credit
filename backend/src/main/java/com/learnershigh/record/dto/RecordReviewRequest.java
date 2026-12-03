package com.learnershigh.record.dto;

// 참고용 점검 요청. 화면에서 아직 저장하지 않은 "활동 과정"·"결과와 배운 점"을 보내면 그 값으로 점검한다.
// 둘 다 null(또는 본문 없음)이면 저장된 4칸으로 점검한다
public record RecordReviewRequest(String process, String result) {
}
