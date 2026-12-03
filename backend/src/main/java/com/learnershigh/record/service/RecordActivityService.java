package com.learnershigh.record.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import com.learnershigh.record.entity.DraftSource;
import com.learnershigh.record.entity.RecordActivity;
import com.learnershigh.record.entity.RecordDraft;
import com.learnershigh.record.repository.RecordActivityRepository;
import com.learnershigh.record.repository.RecordDraftRepository;

// 세특 활동 체크리스트: 활동 제안(규칙 기반), 고른 활동 추가·수정·삭제, "했어요" 체크, 참고용 점검.
// 고치는 동작은 초안을 고칠 수 있는 상태(작성 중·수정 요청)에서만 된다. 제출 후에는 보기만 하고, 제출 취소 후 다시 고친다
@Service
public class RecordActivityService {

	static final int TITLE_MAX_LENGTH = 200;

	private final RecordDraftRepository draftRepository;
	private final RecordActivityRepository activityRepository;
	private final RecordGuidelineService guidelineService;
	private final RecordReviewer reviewer;

	public RecordActivityService(
			RecordDraftRepository draftRepository,
			RecordActivityRepository activityRepository,
			RecordGuidelineService guidelineService,
			RecordReviewer reviewer) {
		this.draftRepository = draftRepository;
		this.activityRepository = activityRepository;
		this.guidelineService = guidelineService;
		this.reviewer = reviewer;
	}

	@Transactional(readOnly = true)
	public RecordActivityBoardResponse board(String draftId) {
		RecordDraft draft = findOwnDraft(draftId);
		List<RecordActivityResponse> activities = activityRepository.findByDraftIdOrderByIdAsc(draft.getId()).stream()
				.map(RecordActivityResponse::from)
				.toList();
		return new RecordActivityBoardResponse(
				String.valueOf(draft.getId()),
				draft.getStatus().isEditableByStudent(),
				hasDirection(draft),
				suggestionsFor(draft),
				activities);
	}

	// 제안 고르기(suggestionKey) 또는 직접 추가(title)
	@Transactional
	public RecordActivityResponse add(String draftId, RecordActivityRequest request) {
		RecordDraft draft = findOwnDraft(draftId);
		requireEditable(draft);
		RecordActivityRequest body = request == null ? new RecordActivityRequest(null, null, null) : request;
		LocalDateTime now = LocalDateTime.now();
		if (body.suggestionKey() != null && !body.suggestionKey().isBlank()) {
			String key = body.suggestionKey().trim();
			ActivitySuggestion suggestion = suggestionsFor(draft).stream()
					.filter(item -> item.key().equals(key))
					.findFirst()
					.orElseThrow(() -> new ValidationException("입력값을 확인하세요.", Map.of("suggestionKey", "지금 고를 수 있는 활동 제안이 아닙니다.")));
			if (activityRepository.existsByDraftIdAndSuggestionKey(draft.getId(), key)) {
				throw new ValidationException("이미 고른 활동입니다.", Map.of("suggestionKey", "이미 고른 활동입니다."));
			}
			return RecordActivityResponse.from(activityRepository.save(
					RecordActivity.create(draft.getId(), suggestion.title(), ActivitySource.SUGGESTED, key, suggestion.careerLinked(), now)));
		}
		String title = requireTitle(body.title());
		return RecordActivityResponse.from(activityRepository.save(
				RecordActivity.create(draft.getId(), title, ActivitySource.CUSTOM, null, Boolean.TRUE.equals(body.careerLinked()), now)));
	}

	// 제목과 학과 연결 여부 수정(careerLinked를 생략하면 그대로 둔다)
	@Transactional
	public RecordActivityResponse edit(String draftId, String activityId, RecordActivityRequest request) {
		RecordDraft draft = findOwnDraft(draftId);
		requireEditable(draft);
		RecordActivity activity = findActivity(draft, activityId);
		RecordActivityRequest body = request == null ? new RecordActivityRequest(null, null, null) : request;
		boolean careerLinked = body.careerLinked() == null ? activity.isCareerLinked() : body.careerLinked();
		activity.edit(requireTitle(body.title()), careerLinked, LocalDateTime.now());
		return RecordActivityResponse.from(activity);
	}

	@Transactional
	public RecordActivityResponse markDone(String draftId, String activityId, ActivityDoneRequest request) {
		RecordDraft draft = findOwnDraft(draftId);
		requireEditable(draft);
		RecordActivity activity = findActivity(draft, activityId);
		if (request == null || request.done() == null) {
			throw new ValidationException("입력값을 확인하세요.", Map.of("done", "체크 여부(done)를 보내세요."));
		}
		activity.markDone(request.done(), LocalDate.now(), LocalDateTime.now());
		return RecordActivityResponse.from(activity);
	}

	// 고른 제안의 체크를 풀 때도 이것으로 지운다
	@Transactional
	public void delete(String draftId, String activityId) {
		RecordDraft draft = findOwnDraft(draftId);
		requireEditable(draft);
		activityRepository.delete(findActivity(draft, activityId));
	}

	// 참고용 점검. 상태와 관계없이 볼 수 있다(제출 후에도 보기만). 본문의 값이 있으면 화면의 아직 저장하지 않은 값으로 점검한다
	@Transactional(readOnly = true)
	public RecordReviewResponse review(String draftId, RecordReviewRequest request) {
		RecordDraft draft = findOwnDraft(draftId);
		boolean useBody = request != null && (request.process() != null || request.result() != null);
		String process = useBody ? orEmpty(request.process()) : draft.getProcess();
		String result = useBody ? orEmpty(request.result()) : draft.getResult();
		GuidelineContext context = guidelineService.buildContext(draft.getSubjectName(), draft.getCourseId());
		List<ReviewInput.Activity> activities = activityRepository.findByDraftIdOrderByIdAsc(draft.getId()).stream()
				.map(activity -> new ReviewInput.Activity(activity.getTitle(), activity.isCareerLinked(), activity.isDone()))
				.toList();
		return reviewer.review(new ReviewInput(draft.getSubjectName(), context.departmentName(), activities, process, result));
	}

	// 채택한 방향이 있는 새 초안에만 제안한다(과거 기록은 제안 없음)
	private List<ActivitySuggestion> suggestionsFor(RecordDraft draft) {
		if (draft.getSource() == DraftSource.PAST || !hasDirection(draft)) {
			return List.of();
		}
		GuidelineContext context = guidelineService.buildContext(draft.getSubjectName(), draft.getCourseId());
		return ActivitySuggestions.build(draft.getGuidelineTitle(), context);
	}

	private static boolean hasDirection(RecordDraft draft) {
		return draft.getGuidelineTitle() != null && !draft.getGuidelineTitle().isBlank();
	}

	private static String requireTitle(String value) {
		String title = value == null ? "" : value.trim();
		if (title.isEmpty()) {
			throw new ValidationException("입력값을 확인하세요.", Map.of("title", "활동 내용을 입력하세요."));
		}
		if (title.length() > TITLE_MAX_LENGTH) {
			throw new ValidationException("입력값을 확인하세요.", Map.of("title", "활동은 " + TITLE_MAX_LENGTH + "자 이하로 입력하세요."));
		}
		return title;
	}

	private static void requireEditable(RecordDraft draft) {
		if (!draft.getStatus().isEditableByStudent()) {
			throw new ValidationException("제출했거나 확인이 끝난 세특의 활동은 바꿀 수 없습니다. 제출을 취소한 뒤 고치세요.", Map.of());
		}
	}

	private static String orEmpty(String value) {
		return value == null ? "" : value;
	}

	private RecordDraft findOwnDraft(String draftId) {
		return parseId(draftId)
				.flatMap(draftRepository::findById)
				.filter(draft -> DemoStudent.ID.equals(draft.getStudentId()))
				.orElseThrow(() -> new NotFoundException("세특을 찾을 수 없습니다."));
	}

	private RecordActivity findActivity(RecordDraft draft, String activityId) {
		return parseId(activityId)
				.flatMap(activityRepository::findById)
				.filter(activity -> draft.getId().equals(activity.getDraftId()))
				.orElseThrow(() -> new NotFoundException("활동을 찾을 수 없습니다."));
	}

	private static Optional<Long> parseId(String value) {
		try {
			return Optional.of(Long.valueOf(value));
		} catch (NumberFormatException | NullPointerException exception) {
			return Optional.empty();
		}
	}

}
