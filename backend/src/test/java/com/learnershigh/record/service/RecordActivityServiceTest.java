package com.learnershigh.record.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.learnershigh.common.DemoStudent;
import com.learnershigh.common.exception.NotFoundException;
import com.learnershigh.common.exception.ValidationException;
import com.learnershigh.record.dto.ActivityDoneRequest;
import com.learnershigh.record.dto.ActivitySuggestion;
import com.learnershigh.record.dto.RecordActivityBoardResponse;
import com.learnershigh.record.dto.RecordActivityRequest;
import com.learnershigh.record.dto.RecordActivityResponse;
import com.learnershigh.record.dto.RecordReviewRequest;
import com.learnershigh.record.dto.RecordReviewResponse;
import com.learnershigh.record.entity.ActivitySource;
import com.learnershigh.record.entity.DraftContent;
import com.learnershigh.record.entity.DraftSource;
import com.learnershigh.record.entity.DraftStatus;
import com.learnershigh.record.entity.RecordActivity;
import com.learnershigh.record.entity.RecordDraft;
import com.learnershigh.record.repository.RecordActivityRepository;
import com.learnershigh.record.repository.RecordDraftRepository;

// 세특 활동 체크리스트: 규칙 기반 활동 제안, 고르기·직접 추가·수정·삭제, "했어요" 체크, 참고용 점검
@ExtendWith(MockitoExtension.class)
class RecordActivityServiceTest {

	@Mock
	private RecordDraftRepository draftRepository;

	@Mock
	private RecordActivityRepository activityRepository;

	@Mock
	private RecordGuidelineService guidelineService;

	private RecordActivityService service;

	private static final GuidelineContext CORE = new GuidelineContext("물리학", "소프트웨어학과", "공학", null, "CORE", 3, 6, 50.0);
	private static final GuidelineContext NOT_IN_ROADMAP = new GuidelineContext("문학", "소프트웨어학과", "공학", null, null, null, null, null);

	@BeforeEach
	void setUp() {
		service = new RecordActivityService(draftRepository, activityRepository, guidelineService, new RuleBasedRecordReviewer());
		lenient().when(activityRepository.save(any(RecordActivity.class))).thenAnswer(invocation -> {
			RecordActivity saved = invocation.getArgument(0);
			ReflectionTestUtils.setField(saved, "id", 100L);
			return saved;
		});
	}

	// ---------- 활동 제안(규칙) ----------

	@Test
	void 방향을_채택하지_않았으면_제안이_없다() {
		assertThat(ActivitySuggestions.build(null, CORE)).isEmpty();
		assertThat(ActivitySuggestions.build("  ", CORE)).isEmpty();
	}

	@Test
	void 같은_입력이면_같은_제안() {
		assertThat(ActivitySuggestions.build("물리학 핵심 개념 하나를 깊게 파고들기", CORE))
				.isEqualTo(ActivitySuggestions.build("물리학 핵심 개념 하나를 깊게 파고들기", CORE));
	}

	@Test
	void 핵심_권장_과목은_학과_전공에_직접_적용하는_활동을_제안한다() {
		List<ActivitySuggestion> suggestions = ActivitySuggestions.build("물리학 핵심 개념 하나를 깊게 파고들기", CORE);
		assertThat(suggestions).hasSizeBetween(2, 3);
		assertThat(suggestions).extracting(ActivitySuggestion::key).containsExactly("direction", "major", "share");
		assertThat(suggestions.get(1).title()).isEqualTo("물리학 개념이 소프트웨어학과 전공에서 쓰이는 사례 하나 찾아 직접 적용해 보기");
		assertThat(suggestions.get(1).careerLinked()).isTrue();
		// 채택한 방향이 이유에 들어간다
		assertThat(suggestions.get(0).reason()).contains("물리학 핵심 개념 하나를 깊게 파고들기");
	}

	@Test
	void 로드맵에_없거나_구분없음인_과목은_과목_역량을_앞세우고_학과_연결은_가볍게() {
		GuidelineContext unspecified = new GuidelineContext("영어Ⅰ", "소프트웨어학과", "공학", null, "UNSPECIFIED", 1, 6, 16.7);
		for (GuidelineContext context : List.of(NOT_IN_ROADMAP, unspecified)) {
			List<ActivitySuggestion> suggestions = ActivitySuggestions.build("방향", context);
			assertThat(suggestions).extracting(ActivitySuggestion::key).containsExactly("direction", "competency", "interest");
			assertThat(suggestions.get(1).careerLinked()).isFalse();
			assertThat(suggestions.get(2).title()).isEqualTo("소프트웨어학과와 겹치는 관심사가 있으면 관련 자료 하나 가볍게 읽어 보기");
			assertThat(suggestions).noneSatisfy(item -> assertThat(item.title()).contains("전공에서 쓰이는"));
		}
	}

	@Test
	void 성취율이_50퍼센트_미만이면_개념_보강_활동을_제안한다() {
		GuidelineContext low = new GuidelineContext("물리학", "소프트웨어학과", "공학", null, "CORE", 3, 6, 50.0, 42.4, "CAUTION");
		List<ActivitySuggestion> suggestions = ActivitySuggestions.build("방향", low);
		assertThat(suggestions.get(2).key()).isEqualTo("basics");
		assertThat(suggestions.get(2).reason()).contains("현재 성취율이 42%");
	}

	@Test
	void 희망_학과가_없으면_학과_연결_없이_과목_중심() {
		GuidelineContext none = new GuidelineContext("문학", null, null, null, null, null, null, null);
		assertThat(ActivitySuggestions.build("방향", none)).extracting(ActivitySuggestion::key)
				.containsExactly("direction", "competency", "share");
		assertThat(ActivitySuggestions.build("방향", none)).noneMatch(ActivitySuggestion::careerLinked);
	}

	// ---------- 활동 고르기·추가·수정·삭제·체크 ----------

	@Test
	void 체크리스트는_제안과_고른_활동을_함께_돌려준다() {
		RecordDraft draft = draft(5L, DraftStatus.DRAFT, "물리학 핵심 개념 하나를 깊게 파고들기");
		when(guidelineService.buildContext("물리학", null)).thenReturn(CORE);
		List<RecordActivity> saved = List.of(activity(9L, 5L, "direction", false));
		when(activityRepository.findByDraftIdOrderByIdAsc(5L)).thenReturn(saved);

		RecordActivityBoardResponse board = service.board("5");

		assertThat(board.editable()).isTrue();
		assertThat(board.directionSelected()).isTrue();
		assertThat(board.suggestions()).hasSize(3);
		assertThat(board.activities()).extracting(RecordActivityResponse::suggestionKey).containsExactly("direction");
	}

	@Test
	void 제안을_고르면_제안의_제목과_학과_연결대로_저장한다() {
		draft(5L, DraftStatus.DRAFT, "방향");
		when(guidelineService.buildContext("물리학", null)).thenReturn(CORE);

		RecordActivityResponse added = service.add("5", new RecordActivityRequest("major", "무시되는 제목", false));

		assertThat(added.source()).isEqualTo("SUGGESTED");
		assertThat(added.title()).isEqualTo("물리학 개념이 소프트웨어학과 전공에서 쓰이는 사례 하나 찾아 직접 적용해 보기");
		assertThat(added.careerLinked()).isTrue();
		assertThat(added.done()).isFalse();
	}

	@Test
	void 없는_제안이나_이미_고른_제안은_거부한다() {
		draft(5L, DraftStatus.DRAFT, "방향");
		when(guidelineService.buildContext("물리학", null)).thenReturn(CORE);
		assertThatThrownBy(() -> service.add("5", new RecordActivityRequest("competency", null, null)))
				.isInstanceOf(ValidationException.class);

		when(activityRepository.existsByDraftIdAndSuggestionKey(5L, "major")).thenReturn(true);
		assertThatThrownBy(() -> service.add("5", new RecordActivityRequest("major", null, null)))
				.isInstanceOf(ValidationException.class).hasMessage("이미 고른 활동입니다.");
	}

	@Test
	void 직접_추가는_제목이_필요하고_방향이_없어도_된다() {
		draft(5L, DraftStatus.DRAFT, null);

		RecordActivityResponse added = service.add("5", new RecordActivityRequest(null, "  코딩 동아리에서 정렬 알고리즘 발표  ", true));
		assertThat(added.source()).isEqualTo("CUSTOM");
		assertThat(added.title()).isEqualTo("코딩 동아리에서 정렬 알고리즘 발표");
		assertThat(added.careerLinked()).isTrue();
		assertThat(added.suggestionKey()).isNull();

		assertThatThrownBy(() -> service.add("5", new RecordActivityRequest(null, " ", null)))
				.isInstanceOfSatisfying(ValidationException.class, error -> assertThat(error.getFieldErrors()).containsKey("title"));
		assertThatThrownBy(() -> service.add("5", new RecordActivityRequest(null, "가".repeat(201), null)))
				.isInstanceOf(ValidationException.class);
	}

	@Test
	void 활동_수정과_했어요_체크는_날짜를_저장하고_풀면_지운다() {
		draft(5L, DraftStatus.REVISION_REQUESTED, "방향");
		RecordActivity activity = activity(9L, 5L, null, false);
		when(activityRepository.findById(9L)).thenReturn(Optional.of(activity));

		RecordActivityResponse edited = service.edit("5", "9", new RecordActivityRequest(null, "고친 활동", null));
		assertThat(edited.title()).isEqualTo("고친 활동");
		assertThat(edited.careerLinked()).isFalse();

		RecordActivityResponse done = service.markDone("5", "9", new ActivityDoneRequest(true));
		assertThat(done.done()).isTrue();
		assertThat(done.doneOn()).isEqualTo(LocalDate.now());

		RecordActivityResponse undone = service.markDone("5", "9", new ActivityDoneRequest(false));
		assertThat(undone.done()).isFalse();
		assertThat(undone.doneOn()).isNull();
	}

	@Test
	void 다른_초안의_활동은_찾을_수_없다() {
		draft(5L, DraftStatus.DRAFT, "방향");
		RecordActivity other = activity(9L, 6L, null, false);
		when(activityRepository.findById(9L)).thenReturn(Optional.of(other));

		assertThatThrownBy(() -> service.delete("5", "9")).isInstanceOf(NotFoundException.class);
		verify(activityRepository, never()).delete(any());
	}

	@Test
	void 제출한_세특은_활동을_바꿀_수_없고_보기만_한다() {
		draft(5L, DraftStatus.SUBMITTED, "방향");
		when(guidelineService.buildContext("물리학", null)).thenReturn(CORE);
		when(activityRepository.findByDraftIdOrderByIdAsc(5L)).thenReturn(List.of());

		assertThat(service.board("5").editable()).isFalse();
		assertThatThrownBy(() -> service.add("5", new RecordActivityRequest(null, "활동", null))).isInstanceOf(ValidationException.class);
		assertThatThrownBy(() -> service.markDone("5", "9", new ActivityDoneRequest(true))).isInstanceOf(ValidationException.class);
		assertThatThrownBy(() -> service.delete("5", "9")).isInstanceOf(ValidationException.class);
		verify(activityRepository, never()).save(any());
	}

	@Test
	void 과거_기록에는_활동_제안이_없다() {
		RecordDraft past = draft(5L, DraftStatus.CONFIRMED, "방향");
		ReflectionTestUtils.setField(past, "source", DraftSource.PAST);
		when(activityRepository.findByDraftIdOrderByIdAsc(5L)).thenReturn(List.of());

		assertThat(service.board("5").suggestions()).isEmpty();
	}

	// ---------- 참고용 점검 ----------

	@Test
	void 활동은_있는데_활동_과정이_짧고_결과가_비고_학과_연결_활동이_없으면_보완할_점() {
		RecordReviewResponse review = new RuleBasedRecordReviewer().review(new ReviewInput("물리학", "소프트웨어학과",
				List.of(new ReviewInput.Activity("활동", false, true)), "실험 세 번 함", ""));

		assertThat(review.improvements()).hasSize(3);
		assertThat(review.improvements().get(0)).contains("\"활동 과정\" 칸이 짧아요(20자 미만)");
		assertThat(review.improvements().get(1)).contains("\"결과와 배운 점\" 칸이 비어 있어요");
		assertThat(review.improvements().get(2)).contains("희망 학과(소프트웨어학과)와 이어지는 활동이 아직 없어요");
		assertThat(review.strengths()).containsExactly("선택한 활동 1개 중 1개를 했어요.");
	}

	@Test
	void 잘_채워져_있으면_잘_쌓인_점만() {
		RecordReviewResponse review = new RuleBasedRecordReviewer().review(new ReviewInput("물리학", "소프트웨어학과",
				List.of(new ReviewInput.Activity("활동", true, false)), "변인을 하나씩 바꿔 가며 같은 실험을 세 번 반복했다.", "오차의 원인을 알게 됐다."));

		assertThat(review.improvements()).isEmpty();
		assertThat(review.strengths()).containsExactly(
				"\"활동 과정\" 칸에 활동한 내용이 적혀 있어요.",
				"\"결과와 배운 점\" 칸이 채워져 있어요.",
				"희망 학과(소프트웨어학과)와 이어지는 활동이 1개 있어요.");
	}

	@Test
	void 활동_과정이_비어_있으면_비어_있다고_안내하고_희망_학과가_없으면_학과_점검은_하지_않는다() {
		RecordReviewResponse review = new RuleBasedRecordReviewer().review(new ReviewInput("물리학", null,
				List.of(new ReviewInput.Activity("활동", false, false)), " ", "배운 점"));
		assertThat(review.improvements()).containsExactly("선택한 활동이 있는데 \"활동 과정\" 칸이 비어 있어요. 무엇을 어떤 순서로 했는지 직접 적어 보세요.");
	}

	@Test
	void 점검은_화면의_저장하지_않은_값을_보내면_그_값으로_한다() {
		draft(5L, DraftStatus.SUBMITTED, "방향");
		when(guidelineService.buildContext("물리학", null)).thenReturn(CORE);
		when(activityRepository.findByDraftIdOrderByIdAsc(5L)).thenReturn(List.of(activity(9L, 5L, "major", true)));

		// 저장된 4칸은 비어 있지만 화면 값으로 점검(제출 후에도 볼 수 있다)
		RecordReviewResponse review = service.review("5", new RecordReviewRequest("변인을 하나씩 바꿔 가며 같은 실험을 세 번 반복했다.", "오차 원인"));
		assertThat(review.improvements()).isEmpty();

		RecordReviewResponse saved = service.review("5", null);
		assertThat(saved.improvements()).hasSize(2);
	}

	private RecordDraft draft(long id, DraftStatus status, String guidelineTitle) {
		RecordDraft draft = RecordDraft.create(DemoStudent.ID, "2-1", "물리학", null, DraftSource.NEW,
				new DraftContent("", "", "", "", guidelineTitle, null), LocalDateTime.of(2026, 11, 1, 9, 0));
		ReflectionTestUtils.setField(draft, "id", id);
		ReflectionTestUtils.setField(draft, "status", status);
		lenient().when(draftRepository.findById(id)).thenReturn(Optional.of(draft));
		return draft;
	}

	private static RecordActivity activity(long id, long draftId, String suggestionKey, boolean careerLinked) {
		RecordActivity activity = RecordActivity.create(draftId, "활동 " + id,
				suggestionKey == null ? ActivitySource.CUSTOM : ActivitySource.SUGGESTED, suggestionKey, careerLinked, LocalDateTime.of(2026, 11, 2, 9, 0));
		ReflectionTestUtils.setField(activity, "id", id);
		return activity;
	}

}
