package com.learnershigh.record.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// 세특 초안 하나에 학생이 고른 활동(체크리스트 한 줄). 활동 내용 기록은 초안의 4칸에 쓴다
@Entity
@Table(name = "record_activity")
public class RecordActivity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "draft_id", nullable = false)
	private Long draftId;

	@Column(nullable = false, length = 200)
	private String title;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 10)
	private ActivitySource source;

	// 제안에서 고른 활동이면 그 제안의 키, 직접 추가한 활동이면 null
	@Column(name = "suggestion_key", length = 30)
	private String suggestionKey;

	@Column(name = "career_linked", nullable = false)
	private boolean careerLinked;

	@Column(nullable = false)
	private boolean done;

	@Column(name = "done_on")
	private LocalDate doneOn;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	protected RecordActivity() {
	}

	public static RecordActivity create(
			Long draftId, String title, ActivitySource source, String suggestionKey, boolean careerLinked, LocalDateTime now) {
		RecordActivity activity = new RecordActivity();
		activity.draftId = draftId;
		activity.title = title;
		activity.source = source;
		activity.suggestionKey = source == ActivitySource.SUGGESTED ? suggestionKey : null;
		activity.careerLinked = careerLinked;
		activity.createdAt = now;
		activity.updatedAt = now;
		return activity;
	}

	// 직접 고친 활동은 제목과 학과 연결 여부만 바꾼다(제안에서 고른 활동도 제목을 고칠 수 있다)
	public void edit(String title, boolean careerLinked, LocalDateTime now) {
		this.title = title;
		this.careerLinked = careerLinked;
		this.updatedAt = now;
	}

	// "했어요" 체크. 풀면 날짜를 지운다
	public void markDone(boolean done, LocalDate today, LocalDateTime now) {
		this.done = done;
		this.doneOn = done ? today : null;
		this.updatedAt = now;
	}

	public Long getId() {
		return id;
	}

	public Long getDraftId() {
		return draftId;
	}

	public String getTitle() {
		return title;
	}

	public ActivitySource getSource() {
		return source;
	}

	public String getSuggestionKey() {
		return suggestionKey;
	}

	public boolean isCareerLinked() {
		return careerLinked;
	}

	public boolean isDone() {
		return done;
	}

	public LocalDate getDoneOn() {
		return doneOn;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

}
