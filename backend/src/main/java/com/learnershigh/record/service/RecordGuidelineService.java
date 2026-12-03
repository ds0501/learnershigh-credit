package com.learnershigh.record.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learnershigh.common.DemoStudent;
import com.learnershigh.common.exception.NotFoundException;
import com.learnershigh.common.exception.ValidationException;
import com.learnershigh.credit.entity.DepartmentSubject;
import com.learnershigh.credit.entity.StudentCourse;
import com.learnershigh.credit.repository.AssessmentRepository;
import com.learnershigh.credit.repository.StudentCourseRepository;
import com.learnershigh.credit.service.CourseCatalogService;
import com.learnershigh.credit.service.CourseEvaluation;
import com.learnershigh.credit.service.CreditCalculationService;
import com.learnershigh.goal.dto.StudentGoalResponse;
import com.learnershigh.goal.service.StudentGoalService;
import com.learnershigh.record.dto.AdoptGuidelineRequest;
import com.learnershigh.record.dto.GuidelinePreviewRequest;
import com.learnershigh.record.dto.GuidelineSuggestion;
import com.learnershigh.record.dto.GuidelineSuggestionsResponse;
import com.learnershigh.record.dto.RecordDraftResponse;
import com.learnershigh.record.entity.RecordDraft;
import com.learnershigh.record.repository.RecordDraftRepository;

// 세특 방향 추천과 채택. 입력은 희망 학과, 목표 대학, 과목명, 희망 학과 로드맵에서의 지정(핵심/권장), 성취율·이수 위험.
// AI가 실패하면 로드맵 기반 고정 안내 3안으로 대체해 항상 3안을 돌려준다. 각 안에는 규칙 기반 근거(basis)를 붙인다
@Service
public class RecordGuidelineService {

	static final int SUGGESTION_COUNT = 3;
	static final int MIN_ITEMS = 2;
	static final int MAX_ITEMS = 3;
	// record_draft.guideline_title 길이
	static final int TITLE_MAX_LENGTH = 200;

	private final RecordDraftRepository draftRepository;
	private final StudentCourseRepository studentCourseRepository;
	private final AssessmentRepository assessmentRepository;
	private final CourseCatalogService catalogService;
	private final CreditCalculationService calculationService;
	private final SubjectRoadmapFinder roadmapFinder;
	private final StudentGoalService goalService;
	private final GuidelineAiClient aiClient;

	public RecordGuidelineService(
			RecordDraftRepository draftRepository,
			StudentCourseRepository studentCourseRepository,
			AssessmentRepository assessmentRepository,
			CourseCatalogService catalogService,
			CreditCalculationService calculationService,
			SubjectRoadmapFinder roadmapFinder,
			StudentGoalService goalService,
			GuidelineAiClient aiClient) {
		this.draftRepository = draftRepository;
		this.studentCourseRepository = studentCourseRepository;
		this.assessmentRepository = assessmentRepository;
		this.catalogService = catalogService;
		this.calculationService = calculationService;
		this.roadmapFinder = roadmapFinder;
		this.goalService = goalService;
		this.aiClient = aiClient;
	}

	// 이미 있는 초안의 과목으로 방향 추천
	public GuidelineSuggestionsResponse suggestForDraft(String draftId) {
		RecordDraft draft = findOwnDraft(draftId);
		return suggest(buildContext(draft.getSubjectName(), draft.getCourseId()));
	}

	// 초안이 아직 없는 카드(등록 과목) 또는 과목명으로 방향 추천. DB에는 아무것도 만들지 않는다
	public GuidelineSuggestionsResponse suggestForSubject(GuidelinePreviewRequest request) {
		Map<String, String> errors = new LinkedHashMap<>();
		String semester = request == null || request.semester() == null ? "" : request.semester().trim();
		if (!RecordDraftService.SEMESTERS.contains(semester)) {
			errors.put("semester", "학기를 선택하세요.");
		}
		String subjectName = request == null || request.subjectName() == null ? "" : request.subjectName().trim();
		Long courseId = null;
		if (request != null && request.courseId() != null && !request.courseId().isBlank()) {
			StudentCourse course = findOwnCourse(request.courseId());
			courseId = course.getId();
			subjectName = catalogService.resolveCourseName(course);
		}
		if (subjectName.isEmpty()) {
			errors.put("subjectName", "과목명을 입력하세요.");
		}
		if (!errors.isEmpty()) {
			throw new ValidationException("입력값을 확인하세요.", errors);
		}
		return suggest(buildContext(subjectName, courseId));
	}

	// 채택한 방향을 저장한다. 4칸은 건드리지 않는다. 학생이 고칠 수 있는 상태(DRAFT, REVISION_REQUESTED)에서만
	@Transactional
	public RecordDraftResponse adopt(String draftId, AdoptGuidelineRequest request) {
		RecordDraft draft = findOwnDraft(draftId);
		if (!draft.getStatus().isEditableByStudent()) {
			throw new ValidationException("제출했거나 확인이 끝난 세특은 수정할 수 없습니다.", Map.of());
		}
		String title = request == null || request.title() == null ? "" : request.title().trim();
		if (title.isEmpty()) {
			throw new ValidationException("입력값을 확인하세요.", Map.of("title", "채택할 방향의 제목이 없습니다."));
		}
		if (title.length() > TITLE_MAX_LENGTH) {
			throw new ValidationException("입력값을 확인하세요.", Map.of("title", "방향 제목은 " + TITLE_MAX_LENGTH + "자 이하여야 합니다."));
		}
		String detail = request.detail() == null || request.detail().isBlank() ? null : request.detail().trim();
		draft.adoptGuideline(title, detail, LocalDateTime.now());
		return RecordDraftResponse.from(draft);
	}

	// AI 안이든 고정 안내든 같은 규칙 기반 근거(희망 학과·로드맵·성취율·이수 위험)를 각 안에 붙인다
	GuidelineSuggestionsResponse suggest(GuidelineContext context) {
		List<String> basis = GuidelineBasis.build(context);
		Optional<List<GuidelineSuggestion>> fromAi = aiClient.suggest(context).flatMap(RecordGuidelineService::normalize);
		String generatedBy = fromAi.isPresent() ? GuidelineSuggestionsResponse.AI : GuidelineSuggestionsResponse.FALLBACK;
		List<GuidelineSuggestion> suggestions = fromAi.orElseGet(() -> FallbackGuidelines.build(context));
		return new GuidelineSuggestionsResponse(generatedBy, suggestions.stream().map(suggestion -> suggestion.withBasis(basis)).toList());
	}

	// AI 응답이 약속한 모양(3안, 예시·포인트 2~3개, 빈 칸 없음)인지 확인한다. 4개 이상이면 앞 3개만, 모자라면 실패로 본다
	static Optional<List<GuidelineSuggestion>> normalize(List<GuidelineSuggestion> suggestions) {
		if (suggestions == null || suggestions.size() < SUGGESTION_COUNT) {
			return Optional.empty();
		}
		List<GuidelineSuggestion> result = suggestions.stream().limit(SUGGESTION_COUNT).map(suggestion -> {
			if (suggestion == null || isBlank(suggestion.title()) || isBlank(suggestion.reason())) {
				return null;
			}
			List<String> examples = cleanItems(suggestion.examples());
			List<String> points = cleanItems(suggestion.points());
			if (examples == null || points == null) {
				return null;
			}
			return new GuidelineSuggestion(suggestion.title().trim(), suggestion.reason().trim(), examples, points);
		}).toList();
		return result.stream().anyMatch(item -> item == null) ? Optional.empty() : Optional.of(result);
	}

	private static List<String> cleanItems(List<String> items) {
		if (items == null) {
			return null;
		}
		List<String> cleaned = items.stream().filter(item -> !isBlank(item)).map(String::trim).limit(MAX_ITEMS).toList();
		return cleaned.size() < MIN_ITEMS ? null : cleaned;
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}

	// 희망 학과·목표 대학, 희망 학과 로드맵에서 이 과목의 지정(핵심/권장), 학점 현황의 성취율·이수 위험을 모은다.
	// 성취율·이수 위험은 등록 과목과 이어진 경우에만(성적 업로드로 반영된 평가 점수도 포함)
	public GuidelineContext buildContext(String subjectName, Long courseId) {
		Optional<StudentCourse> course = Optional.ofNullable(courseId).flatMap(studentCourseRepository::findById)
				.filter(found -> DemoStudent.ID.equals(found.getStudentId()));
		CourseEvaluation evaluation = course
				.map(found -> calculationService.evaluate(found, assessmentRepository.findByStudentCourseIdOrderByIdAsc(found.getId())))
				.orElse(null);
		Double achievementRate = evaluation == null ? null : evaluation.achievementRate();
		String riskLevel = evaluation == null ? null : evaluation.riskLevel().name();

		StudentGoalResponse goal = goalService.getGoal();
		if (goal == null) {
			return new GuidelineContext(subjectName, null, null, null, null, null, null, null, achievementRate, riskLevel);
		}
		Optional<DepartmentSubject> roadmapSubject = roadmapFinder.forDepartment(Long.valueOf(goal.department().id()))
				.find(course.map(StudentCourse::getCatalogId).orElse(null), subjectName);
		return new GuidelineContext(
				subjectName,
				goal.department().name(),
				goal.department().field(),
				goal.targetUniversity(),
				roadmapSubject.map(DepartmentSubject::getDesignationType).orElse(null),
				roadmapSubject.map(DepartmentSubject::getRequiredUniversityCount).orElse(null),
				roadmapSubject.map(DepartmentSubject::getTotalUniversityCount).orElse(null),
				roadmapSubject.map(subject -> subject.getRatioPercent().doubleValue()).orElse(null),
				achievementRate,
				riskLevel);
	}

	private RecordDraft findOwnDraft(String draftId) {
		return parseId(draftId).flatMap(draftRepository::findById)
				.filter(draft -> DemoStudent.ID.equals(draft.getStudentId()))
				.orElseThrow(() -> new NotFoundException("세특을 찾을 수 없습니다."));
	}

	private StudentCourse findOwnCourse(String courseId) {
		return parseId(courseId).flatMap(studentCourseRepository::findById)
				.filter(course -> DemoStudent.ID.equals(course.getStudentId()))
				.orElseThrow(() -> new NotFoundException("과목을 찾을 수 없습니다."));
	}

	private static Optional<Long> parseId(String value) {
		try {
			return Optional.of(Long.valueOf(value));
		} catch (NumberFormatException | NullPointerException exception) {
			return Optional.empty();
		}
	}

}
