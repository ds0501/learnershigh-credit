package com.learnershigh.record.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.learnershigh.common.DemoStudent;
import com.learnershigh.credit.entity.Department;
import com.learnershigh.credit.repository.DepartmentRepository;
import com.learnershigh.goal.dto.SaveStudentGoalRequest;
import com.learnershigh.goal.service.StudentGoalService;
import com.learnershigh.record.dto.ActivitySuggestion;
import com.learnershigh.record.entity.ActivitySource;
import com.learnershigh.record.entity.DraftContent;
import com.learnershigh.record.entity.DraftSource;
import com.learnershigh.record.entity.RecordActivity;
import com.learnershigh.record.entity.RecordDraft;
import com.learnershigh.record.repository.RecordActivityRepository;
import com.learnershigh.record.repository.RecordDraftRepository;

// 시연용 세특 샘플 데이터(개발 환경 전용). 프로필 dev이고 record.sample-data 값을 줬을 때만 만들어진다. 운영(프로필 dev 아님)에서는 빈이 생기지 않는다.
//   넣기: --spring.profiles.active=dev --record.sample-data=load
//   지우기: --spring.profiles.active=dev --record.sample-data=clear
// 데모 학생(id "0")의 2학년 1학기에 과목 4개(확률과 통계, 정보, 영어Ⅰ, 물리학)의 세특·활동·체크를 만든다. 실제 개인정보는 없다.
// 2학년 1학기에 세특이 하나라도 있으면 넣지 않는다(그래서 지울 때 이 학기의 샘플 과목 이름으로 지워도 학생이 만든 것을 지우지 않는다).
// 희망 학과가 없으면 소프트웨어학과로 저장하고, 이미 있으면 바꾸지 않는다. 지울 때 희망 학과는 그대로 둔다
@Component
@Profile("dev")
@ConditionalOnProperty(name = "record.sample-data")
public class RecordSampleDataRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(RecordSampleDataRunner.class);

	static final String SEMESTER = "2-1";
	static final String DEPARTMENT_NAME = "소프트웨어학과";
	static final List<String> SUBJECTS = List.of("확률과 통계", "정보", "영어Ⅰ", "물리학");

	private final String action;
	private final RecordDraftRepository draftRepository;
	private final RecordActivityRepository activityRepository;
	private final RecordGuidelineService guidelineService;
	private final StudentGoalService goalService;
	private final DepartmentRepository departmentRepository;

	public RecordSampleDataRunner(
			@Value("${record.sample-data}") String action,
			RecordDraftRepository draftRepository,
			RecordActivityRepository activityRepository,
			RecordGuidelineService guidelineService,
			StudentGoalService goalService,
			DepartmentRepository departmentRepository) {
		this.action = action == null ? "" : action.trim();
		this.draftRepository = draftRepository;
		this.activityRepository = activityRepository;
		this.guidelineService = guidelineService;
		this.goalService = goalService;
		this.departmentRepository = departmentRepository;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		switch (action) {
			case "load" -> load();
			case "clear" -> clear();
			default -> log.warn("record.sample-data는 load 또는 clear만 쓸 수 있습니다. 받은 값: {}", action);
		}
	}

	void load() {
		if (!draftRepository.findByStudentIdAndSemesterOrderByIdAsc(DemoStudent.ID, SEMESTER).isEmpty()) {
			log.warn("[샘플] 데모 학생의 {} 세특이 이미 있어 샘플을 넣지 않습니다. 먼저 clear로 지우거나 그 학기 세특을 정리하세요.", SEMESTER);
			return;
		}
		ensureGoal();
		LocalDateTime now = LocalDateTime.now();
		LocalDate today = LocalDate.now();

		// 1) 확률과 통계(핵심): 방향·활동 2개(모두 했어요)·4칸 모두 작성 → 제출까지 끝난 상태
		RecordDraft statistics = draft("확률과 통계", now, new DraftContent(
				"수업에서 조건부 확률을 배우며 추천 앱이 내 취향을 어떻게 맞히는지 궁금해졌다.",
				"베이즈 정리를 다룬 자료 두 편을 읽고, 반 친구 30명의 간식 선호 설문으로 조건부 확률 표를 만들어 추천 규칙을 직접 세워 보았다.",
				"표본이 작으면 추천이 한쪽으로 쏠린다는 것을 알게 되었고, 데이터 양과 정확도의 관계를 더 알아보고 싶어졌다.",
				"소프트웨어학과에서 배우는 추천 시스템의 기초가 확률이라는 점을 확인했다.",
				"확률과 통계 내용을 소프트웨어학과 전공 문제에 적용해 보기", "샘플 데이터: 채택한 방향 참고 내용"));
		addSuggested(statistics, ActivitySuggestions.KEY_DIRECTION, today.minusDays(20), now);
		addSuggested(statistics, ActivitySuggestions.KEY_MAJOR, today.minusDays(12), now);
		statistics.submit(now);

		// 2) 정보(핵심): 방향·활동 2개(1개 했어요), "활동 과정"이 짧고 "결과와 배운 점"이 비어 있음 → 점검 안내가 보완할 점을 보여 준다
		RecordDraft informatics = draft("정보", now, new DraftContent(
				"정렬 알고리즘마다 속도가 왜 다른지 궁금했다.", "정렬 세 가지 비교함.", "", "소프트웨어학과",
				"정보 핵심 개념 하나를 깊게 파고들기", "샘플 데이터: 채택한 방향 참고 내용"));
		addSuggested(informatics, ActivitySuggestions.KEY_DIRECTION, today.minusDays(5), now);
		activityRepository.save(RecordActivity.create(informatics.getId(), "파이썬으로 정렬 알고리즘 3개의 실행 시간 비교하기",
				ActivitySource.CUSTOM, null, true, now));

		// 3) 영어Ⅰ(로드맵 구분없음 → 과목 역량 중심): 활동 1개(아직), 4칸 작성, 학과와 이어지는 활동 없음
		RecordDraft english = draft("영어Ⅰ", now, new DraftContent(
				"영어 발표 수업에서 내 생각을 짧게 정리하는 것이 어려웠다.",
				"모둠 발표에서 자료 조사와 발표 원고 정리를 맡아, 핵심 문장을 세 번 고쳐 쓰고 친구들에게 피드백을 받았다.",
				"짧은 문장으로 핵심을 먼저 말하는 연습이 발표 전달력을 높인다는 것을 배웠다.", "",
				"영어Ⅰ에서 키운 역량을 구체적으로 남기기", "샘플 데이터: 채택한 방향 참고 내용"));
		addSuggested(english, ActivitySuggestions.KEY_COMPETENCY, null, now);

		// 4) 물리학(핵심): 아직 방향을 고르지 않은 빈 초안
		draft("물리학", now, new DraftContent("", "", "", "", null, null));

		log.info("[샘플] 데모 학생의 {} 세특 샘플 {}개를 넣었습니다: {}", SEMESTER, SUBJECTS.size(), SUBJECTS);
	}

	void clear() {
		List<RecordDraft> drafts = draftRepository.findByStudentIdAndSemesterOrderByIdAsc(DemoStudent.ID, SEMESTER).stream()
				.filter(draft -> SUBJECTS.contains(draft.getSubjectName()))
				.toList();
		drafts.forEach(draft -> activityRepository.deleteAll(activityRepository.findByDraftIdOrderByIdAsc(draft.getId())));
		draftRepository.deleteAll(drafts);
		log.info("[샘플] 데모 학생의 {} 세특 샘플 {}개와 그 활동을 지웠습니다(희망 학과는 그대로 둡니다).", SEMESTER, drafts.size());
	}

	private void ensureGoal() {
		if (goalService.getGoal() != null) {
			if (!DEPARTMENT_NAME.equals(goalService.getGoal().department().name())) {
				log.warn("[샘플] 희망 학과가 이미 {}로 저장돼 있어 바꾸지 않습니다. 샘플 문구는 지금 희망 학과 기준으로 보입니다.",
						goalService.getGoal().department().name());
			}
			return;
		}
		Department department = departmentRepository.findLatestEffectiveYear()
				.map(departmentRepository::findByEffectiveYear)
				.orElse(List.of()).stream()
				.filter(item -> DEPARTMENT_NAME.equals(item.getName()))
				.findFirst()
				.orElse(null);
		if (department == null) {
			log.warn("[샘플] 학과 목록에 {}가 없어 희망 학과를 저장하지 않았습니다.", DEPARTMENT_NAME);
			return;
		}
		goalService.saveGoal(new SaveStudentGoalRequest(String.valueOf(department.getId()), null));
	}

	private RecordDraft draft(String subjectName, LocalDateTime now, DraftContent content) {
		return draftRepository.save(RecordDraft.create(DemoStudent.ID, SEMESTER, subjectName, null, DraftSource.NEW, content, now));
	}

	// 활동 제안 규칙(ActivitySuggestions)이 이 초안에 내놓는 제안 그대로 고른다. doneOn이 있으면 그날 "했어요"를 체크한 것으로 둔다
	private void addSuggested(RecordDraft draft, String key, LocalDate doneOn, LocalDateTime now) {
		GuidelineContext context = guidelineService.buildContext(draft.getSubjectName(), draft.getCourseId());
		ActivitySuggestion suggestion = ActivitySuggestions.build(draft.getGuidelineTitle(), context).stream()
				.filter(item -> item.key().equals(key))
				.findFirst()
				.orElse(null);
		if (suggestion == null) {
			log.warn("[샘플] {}에는 {} 제안이 없어 건너뜁니다.", draft.getSubjectName(), key);
			return;
		}
		RecordActivity activity = RecordActivity.create(draft.getId(), suggestion.title(), ActivitySource.SUGGESTED, key,
				suggestion.careerLinked(), now);
		if (doneOn != null) {
			activity.markDone(true, doneOn, now);
		}
		activityRepository.save(activity);
	}

}
