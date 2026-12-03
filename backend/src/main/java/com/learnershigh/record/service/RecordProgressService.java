package com.learnershigh.record.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learnershigh.common.DemoStudent;
import com.learnershigh.credit.entity.DepartmentSubject;
import com.learnershigh.credit.repository.StudentCourseRepository;
import com.learnershigh.goal.dto.StudentGoalResponse;
import com.learnershigh.goal.service.StudentGoalService;
import com.learnershigh.record.dto.RecordDraftListResponse;
import com.learnershigh.record.dto.RecordProgressResponse;
import com.learnershigh.record.dto.RecordProgressResponse.StageInfo;
import com.learnershigh.record.dto.RecordProgressResponse.StageState;
import com.learnershigh.record.entity.RecordActivity;
import com.learnershigh.record.entity.RecordDraft;
import com.learnershigh.record.repository.RecordActivityRepository;
import com.learnershigh.record.repository.RecordDraftRepository;

// 세특 진행 현황판: 학기의 모든 과목(세특 카드)마다 진행 단계와 희망 학과 로드맵 지정을 계산한다.
// 진행 상태는 저장하지 않고 기존 데이터(방향 채택 여부, 고른 활동, 저장된 "활동 과정", 초안 상태)에서 매번 계산한다
@Service
public class RecordProgressService {

	public static final String DIRECTION = "DIRECTION";
	public static final String ACTIVITY_RECORD = "ACTIVITY_RECORD";
	public static final String SUBMIT = "SUBMIT";

	public static final String DONE = "DONE";
	public static final String TODO = "TODO";
	public static final String SKIPPED = "SKIPPED";

	// 방향 선택 → 활동 기록 → 제출
	static final List<StageInfo> STAGES = List.of(
			new StageInfo(DIRECTION, "방향 선택"),
			new StageInfo(ACTIVITY_RECORD, "활동 기록"),
			new StageInfo(SUBMIT, "제출"));

	// 현황판에서 배지로 강조하는 로드맵 지정
	private static final Set<String> HIGHLIGHTED_DESIGNATIONS = Set.of("CORE", "RECOMMENDED");

	private final RecordDraftService draftService;
	private final RecordDraftRepository draftRepository;
	private final RecordActivityRepository activityRepository;
	private final StudentCourseRepository studentCourseRepository;
	private final StudentGoalService goalService;
	private final SubjectRoadmapFinder roadmapFinder;

	public RecordProgressService(
			RecordDraftService draftService,
			RecordDraftRepository draftRepository,
			RecordActivityRepository activityRepository,
			StudentCourseRepository studentCourseRepository,
			StudentGoalService goalService,
			SubjectRoadmapFinder roadmapFinder) {
		this.draftService = draftService;
		this.draftRepository = draftRepository;
		this.activityRepository = activityRepository;
		this.studentCourseRepository = studentCourseRepository;
		this.goalService = goalService;
		this.roadmapFinder = roadmapFinder;
	}

	// 카드 목록과 순서는 GET /drafts와 같다(학기 검증도 같음)
	@Transactional(readOnly = true)
	public RecordProgressResponse progress(String semester) {
		RecordDraftListResponse list = draftService.list(semester);
		String[] parts = list.semester().split("-");
		Map<Long, RecordDraft> draftsById = draftRepository.findByStudentIdAndSemesterOrderByIdAsc(DemoStudent.ID, list.semester()).stream()
				.collect(Collectors.toMap(RecordDraft::getId, Function.identity()));
		Map<Long, Long> activityCountByDraftId = draftsById.isEmpty() ? Map.of()
				: activityRepository.findByDraftIdIn(draftsById.keySet()).stream()
						.collect(Collectors.groupingBy(RecordActivity::getDraftId, Collectors.counting()));
		Map<Long, Long> catalogIdByCourseId = new HashMap<>();
		studentCourseRepository.findByStudentIdAndGradeYearAndTermOrderByIdAsc(DemoStudent.ID, Integer.valueOf(parts[0]), Integer.valueOf(parts[1]))
				.forEach(course -> catalogIdByCourseId.put(course.getId(), course.getCatalogId()));

		StudentGoalResponse goal = goalService.getGoal();
		SubjectRoadmapFinder.Index roadmap = goal == null ? null : roadmapFinder.forDepartment(Long.valueOf(goal.department().id()));

		List<RecordProgressResponse.Item> items = list.items().stream().map(card -> {
			RecordDraft draft = card.id() == null ? null : draftsById.get(Long.valueOf(card.id()));
			boolean directionSelected = draft != null && draft.getGuidelineTitle() != null && !draft.getGuidelineTitle().isBlank();
			int activityCount = draft == null ? 0 : activityCountByDraftId.getOrDefault(draft.getId(), 0L).intValue();
			boolean processWritten = draft != null && draft.getProcess() != null && !draft.getProcess().isBlank();
			Long catalogId = card.courseId() == null ? null : catalogIdByCourseId.get(Long.valueOf(card.courseId()));
			String designation = roadmap == null ? null : roadmap.find(catalogId, card.subjectName())
					.map(DepartmentSubject::getDesignationType)
					.filter(HIGHLIGHTED_DESIGNATIONS::contains)
					.orElse(null);
			List<StageState> stages = stagesOf(card.status(), card.source(), directionSelected, activityCount, processWritten);
			int doneCount = (int) stages.stream().filter(stage -> DONE.equals(stage.state())).count();
			return new RecordProgressResponse.Item(card, designation, directionSelected, activityCount, stages, doneCount);
		}).toList();
		return new RecordProgressResponse(list.semester(), STAGES, items);
	}

	// 과목 하나의 단계 상태.
	// 방향 선택: 채택한 방향(guideline_title)이 있으면 DONE, 그 밖은 TODO.
	// 활동 기록: 고른 활동이 1개 이상이고 4칸 중 "활동 과정"이 저장돼 있으면 DONE, 그 밖은 TODO.
	// 과거 기록(PAST)은 방향 선택·활동 기록 모두 SKIPPED(해당 없음). 제출: SUBMITTED·CONFIRMED(과거 기록 포함)면 DONE, 그 밖은 TODO
	static List<StageState> stagesOf(String status, String source, boolean directionSelected, int activityCount, boolean processWritten) {
		boolean past = "PAST".equals(source);
		String direction = past ? SKIPPED : directionSelected ? DONE : TODO;
		String activityRecord = past ? SKIPPED : activityCount > 0 && processWritten ? DONE : TODO;
		String submit = "SUBMITTED".equals(status) || "CONFIRMED".equals(status) ? DONE : TODO;
		return List.of(
				new StageState(DIRECTION, direction),
				new StageState(ACTIVITY_RECORD, activityRecord),
				new StageState(SUBMIT, submit));
	}

}
