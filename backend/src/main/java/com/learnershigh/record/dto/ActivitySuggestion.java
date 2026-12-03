package com.learnershigh.record.dto;

// "이번 학기에 할 활동" 제안 하나(규칙 기반). key로 이미 고른 제안인지 알아본다.
// careerLinked: 희망 학과와 이어지는 활동인지(점검 안내의 "학과와 이어지는 활동" 판단에 쓴다)
public record ActivitySuggestion(String key, String title, String reason, boolean careerLinked) {
}
