package com.learnershigh.record.dto;

// "했어요" 체크 요청. done이 true면 오늘 날짜를 함께 저장하고, false면 날짜를 지운다
public record ActivityDoneRequest(Boolean done) {
}
