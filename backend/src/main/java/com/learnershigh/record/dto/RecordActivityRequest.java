package com.learnershigh.record.dto;

// 활동 추가·수정 요청. 제안을 고를 때는 suggestionKey만 보내면 제목·학과 연결은 제안대로 저장한다.
// 직접 추가·수정할 때는 title(필수, 200자 이하)과 careerLinked(희망 학과와 이어지는지, 생략하면 false)를 보낸다
public record RecordActivityRequest(String suggestionKey, String title, Boolean careerLinked) {
}
