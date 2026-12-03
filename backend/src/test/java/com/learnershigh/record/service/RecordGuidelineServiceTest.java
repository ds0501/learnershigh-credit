package com.learnershigh.record.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
import com.learnershigh.credit.entity.CourseCatalog;
import com.learnershigh.credit.entity.DepartmentSubject;
import com.learnershigh.credit.entity.StudentCourse;
import com.learnershigh.credit.dto.RiskLevel;
import com.learnershigh.credit.repository.AssessmentRepository;
import com.learnershigh.credit.repository.CourseCatalogRepository;
import com.learnershigh.credit.repository.DepartmentSubjectRepository;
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
import com.learnershigh.record.entity.DraftContent;
import com.learnershigh.record.entity.DraftSource;
import com.learnershigh.record.entity.DraftStatus;
import com.learnershigh.record.entity.RecordDraft;
import com.learnershigh.record.repository.RecordDraftRepository;

// 세특 방향 추천·채택. AI 호출은 가짜(FakeAi)로 바꿔 실제 API를 부르지 않는다
@ExtendWith(MockitoExtension.class)
class RecordGuidelineServiceTest {

	@Mock
	private RecordDraftRepository draftRepository;

	@Mock
	private StudentCourseRepository studentCourseRepository;

	@Mock
	private CourseCatalogRepository catalogRepository;

	@Mock
	private CourseCatalogService catalogService;

	@Mock
	private DepartmentSubjectRepository departmentSubjectRepository;

	@Mock
	private StudentGoalService goalService;

	@Mock
	private AssessmentRepository assessmentRepository;

	@Mock
	private CreditCalculationService calculationService;

	private FakeAi ai;
	private RecordGuidelineService service;

	// AI 대신 정해 둔 결과를 돌려주고, 받은 입력을 기록한다
	static class FakeAi implements GuidelineAiClient {
		Optional<List<GuidelineSuggestion>> result = Optional.empty();
		final List<GuidelineContext> received = new ArrayList<>();

		@Override
		public Optional<List<GuidelineSuggestion>> suggest(GuidelineContext context) {
			received.add(context);
			return result;
		}
	}

	@BeforeEach
	void setUp() {
		ai = new FakeAi();
		service = new RecordGuidelineService(draftRepository, studentCourseRepository, assessmentRepository, catalogService,
				calculationService, new SubjectRoadmapFinder(departmentSubjectRepository, catalogRepository), goalService, ai);
	}

	// 학점 현황 평가 결과(성취율·위험 단계)를 정해 둔다
	private void evaluation(Double achievementRate, RiskLevel riskLevel) {
		when(calculationService.evaluate(any(StudentCourse.class), any())).thenReturn(new CourseEvaluation(achievementRate, 100.0, riskLevel, null));
	}

	// 근거(basis)

	@Test
	void 근거는_희망_학과_로드맵_성취율_이수_위험에서_만들고_AI_성공과_실패에_같은_근거를_붙인다() {
		goalWithRoadmap();
		course(16L, 12L, "통합과학2");
		draft(5L, 16L, "통합과학2", DraftStatus.DRAFT);
		evaluation(35.4, RiskLevel.RISK);
		List<String> expected = List.of(
				"희망 학과 컴퓨터공학과의 핵심 과목이에요(조사 대학 12곳 중 8곳 지정).",
				"현재 성취율은 35%예요.",
				"지금은 이수 위험 단계라 기본 개념을 다지는 활동이 함께 필요해요.");

		ai.result = Optional.of(List.of(suggestion("가"), suggestion("나"), suggestion("다")));
		GuidelineSuggestionsResponse fromAi = service.suggestForDraft("5");
		ai.result = Optional.empty();
		GuidelineSuggestionsResponse fallback = service.suggestForDraft("5");

		assertThat(fromAi.generatedBy()).isEqualTo("AI");
		assertThat(fallback.generatedBy()).isEqualTo("FALLBACK");
		fromAi.suggestions().forEach(item -> assertThat(item.basis()).isEqualTo(expected));
		fallback.suggestions().forEach(item -> assertThat(item.basis()).isEqualTo(expected));
		assertThat(ai.received.get(0).achievementRate()).isEqualTo(35.4);
		assertThat(ClaudeGuidelineAiClient.userMessage(ai.received.get(0))).contains("현재 성취율: 35%", "이수 상태: 이수 위험");
	}

	@Test
	void 데이터가_없는_근거_항목은_뺀다_주의_단계와_로드맵에_없는_과목() {
		when(goalService.getGoal()).thenReturn(
				new StudentGoalResponse(new StudentGoalResponse.GoalDepartment("26", "컴퓨터공학과", "공학"), null));
		when(departmentSubjectRepository.findByDepartmentIdOrderByRatioPercentDesc(26L)).thenReturn(List.of());
		course(18L, 30L, "음악");
		draft(6L, 18L, "음악", DraftStatus.DRAFT);
		evaluation(46.0, RiskLevel.CAUTION);

		assertThat(service.suggestForDraft("6").suggestions().get(0).basis()).containsExactly(
				"희망 학과는 컴퓨터공학과이고, 음악은 학과 로드맵에 없는 과목이에요.",
				"현재 성취율은 46%예요.",
				"지금은 주의 단계(성취율 40~50%)라 개념을 다지는 활동도 함께 챙기면 좋아요.");
	}

	@Test
	void 정상_단계면_이수_위험_줄을_빼고_희망_학과가_없으면_성취율만() {
		when(goalService.getGoal()).thenReturn(null);
		course(11L, 2L, "공통국어2");
		draft(7L, 11L, "공통국어2", DraftStatus.DRAFT);
		evaluation(78.0, RiskLevel.NORMAL);

		assertThat(service.suggestForDraft("7").suggestions().get(0).basis()).containsExactly("현재 성취율은 78%예요.");
	}

	@Test
	void 근거로_쓸_데이터가_하나도_없으면_빈_목록이고_기존_이유_문구는_그대로() {
		when(goalService.getGoal()).thenReturn(null);
		draft(8L, null, "독서", DraftStatus.DRAFT);

		GuidelineSuggestionsResponse response = service.suggestForDraft("8");

		assertThat(response.suggestions()).allSatisfy(item -> assertThat(item.basis()).isEmpty());
		assertThat(response.suggestions().get(0).reason()).startsWith("희망 학과가 아직 없어 과목 자체에 집중했어요.");
	}

	private static GuidelineSuggestion suggestion(String title) {
		return new GuidelineSuggestion(title, "이유", List.of("예시1", "예시2"), List.of("포인트1", "포인트2"));
	}

	private RecordDraft draft(long id, Long courseId, String subjectName, DraftStatus status) {
		RecordDraft draft = RecordDraft.create(DemoStudent.ID, "1-2", subjectName, courseId, DraftSource.NEW,
				new DraftContent("동기", "과정", "", "", null, null), LocalDateTime.of(2026, 11, 1, 9, 0));
		ReflectionTestUtils.setField(draft, "id", id);
		ReflectionTestUtils.setField(draft, "status", status);
		lenient().when(draftRepository.findById(id)).thenReturn(Optional.of(draft));
		return draft;
	}

	// 희망 학과 컴퓨터공학과(26), 목표 대학 서울대학교. 로드맵에서 통합과학2(catalog 12)가 핵심, 8/12곳
	private void goalWithRoadmap() {
		when(goalService.getGoal()).thenReturn(
				new StudentGoalResponse(new StudentGoalResponse.GoalDepartment("26", "컴퓨터공학과", "공학"), "서울대학교"));
		DepartmentSubject roadmap = mock(DepartmentSubject.class);
		lenient().when(roadmap.getCatalogId()).thenReturn(12L);
		lenient().when(roadmap.getDesignationType()).thenReturn("CORE");
		lenient().when(roadmap.getRequiredUniversityCount()).thenReturn(8);
		lenient().when(roadmap.getTotalUniversityCount()).thenReturn(12);
		lenient().when(roadmap.getRatioPercent()).thenReturn(new BigDecimal("66.67"));
		when(departmentSubjectRepository.findByDepartmentIdOrderByRatioPercentDesc(26L)).thenReturn(List.of(roadmap));
	}

	private StudentCourse course(long id, long catalogId, String name) {
		StudentCourse course = mock(StudentCourse.class);
		lenient().when(course.getId()).thenReturn(id);
		lenient().when(course.getCatalogId()).thenReturn(catalogId);
		lenient().when(course.getStudentId()).thenReturn(DemoStudent.ID);
		lenient().when(catalogService.resolveCourseName(course)).thenReturn(name);
		lenient().when(studentCourseRepository.findById(id)).thenReturn(Optional.of(course));
		return course;
	}

	@Test
	void AI가_3안을_주면_그대로_돌려주고_입력에_희망_학과_목표_대학_과목_로드맵_지정이_들어간다() {
		goalWithRoadmap();
		course(16L, 12L, "통합과학2");
		draft(5L, 16L, "통합과학2", DraftStatus.DRAFT);
		ai.result = Optional.of(List.of(suggestion("가"), suggestion("나"), suggestion("다")));

		GuidelineSuggestionsResponse response = service.suggestForDraft("5");

		assertThat(response.generatedBy()).isEqualTo("AI");
		assertThat(response.suggestions()).extracting(GuidelineSuggestion::title).containsExactly("가", "나", "다");
		GuidelineContext input = ai.received.get(0);
		assertThat(input.subjectName()).isEqualTo("통합과학2");
		assertThat(input.departmentName()).isEqualTo("컴퓨터공학과");
		assertThat(input.targetUniversity()).isEqualTo("서울대학교");
		assertThat(input.designationType()).isEqualTo("CORE");
		assertThat(input.designationLabel()).isEqualTo("핵심");
		assertThat(ClaudeGuidelineAiClient.userMessage(input))
				.contains("과목: 통합과학2", "희망 학과: 컴퓨터공학과", "목표 대학: 서울대학교", "핵심 과목 (조사 대학 12곳 중 8곳 지정)", "완성된 세특 문장은 쓰지 마");
	}

	@Test
	void 프롬프트에_완성된_세특_문장을_쓰지_말라고_명시한다() {
		assertThat(ClaudeGuidelineAiClient.SYSTEM_PROMPT).contains("완성된 세특 문장을 절대 쓰지 마라", "방향만 제안한다");
	}

	@Test
	void AI가_실패하면_로드맵_기반_고정_안내_3안으로_대체() {
		goalWithRoadmap();
		course(16L, 12L, "통합과학2");
		draft(5L, 16L, "통합과학2", DraftStatus.DRAFT);
		ai.result = Optional.empty();

		GuidelineSuggestionsResponse response = service.suggestForDraft("5");

		assertThat(response.generatedBy()).isEqualTo("FALLBACK");
		assertThat(response.suggestions()).hasSize(3);
		// 로드맵 지정 문장은 근거 블록에만 있고 이유 문장에는 반복하지 않는다
		assertThat(response.suggestions().get(0).reason()).doesNotContain("조사 대학", "지정한 대학");
		assertThat(response.suggestions().get(0).basis().get(0)).contains("핵심 과목", "조사 대학 12곳 중 8곳");
		response.suggestions().forEach(item -> {
			assertThat(item.examples()).hasSizeBetween(2, 3);
			assertThat(item.points()).hasSizeBetween(2, 3);
		});
	}

	@Test
	void AI_응답_모양이_틀리면_고정_안내로_대체_4안_이상이면_앞_3안만() {
		when(goalService.getGoal()).thenReturn(null);
		draft(5L, null, "독서", DraftStatus.DRAFT);

		ai.result = Optional.of(List.of(suggestion("가"), suggestion("나")));
		assertThat(service.suggestForDraft("5").generatedBy()).isEqualTo("FALLBACK");

		ai.result = Optional.of(List.of(suggestion("가"), suggestion("나"),
				new GuidelineSuggestion("다", "이유", List.of("예시 하나뿐"), List.of("포인트1", "포인트2"))));
		assertThat(service.suggestForDraft("5").generatedBy()).isEqualTo("FALLBACK");

		ai.result = Optional.of(List.of(suggestion("가"), suggestion("나"), suggestion("다"), suggestion("라")));
		GuidelineSuggestionsResponse response = service.suggestForDraft("5");
		assertThat(response.generatedBy()).isEqualTo("AI");
		assertThat(response.suggestions()).extracting(GuidelineSuggestion::title).containsExactly("가", "나", "다");
	}

	@Test
	void 고정_안내의_조사는_받침에_맞춘다() {
		assertThat(FallbackGuidelines.josa("음악", "과", "와")).isEqualTo("과");
		assertThat(FallbackGuidelines.josa("확률과 통계", "을", "를")).isEqualTo("를");
		assertThat(FallbackGuidelines.josa("소프트웨어학과", "을", "를")).isEqualTo("를");
	}

	@Test
	void 숫자로_끝나는_과목명은_숫자를_읽는_소리로_조사를_고른다() {
		// 받침 없음: 2(이) 4(사) 5(오) 9(구)
		assertThat("공통수학2" + FallbackGuidelines.josa("공통수학2", "을", "를")).isEqualTo("공통수학2를");
		assertThat("공통수학2" + FallbackGuidelines.josa("공통수학2", "과", "와")).isEqualTo("공통수학2와");
		assertThat("한국사2" + FallbackGuidelines.josa("한국사2", "을", "를")).isEqualTo("한국사2를");
		assertThat("과학탐구실험2" + FallbackGuidelines.josa("과학탐구실험2", "을", "를")).isEqualTo("과학탐구실험2를");
		for (String digit : List.of("2", "4", "5", "9")) {
			assertThat(FallbackGuidelines.josa("과목" + digit, "을", "를")).as(digit).isEqualTo("를");
		}
		// 받침 있음: 0(영) 1(일) 3(삼) 6(육) 7(칠) 8(팔)
		assertThat("물리학1" + FallbackGuidelines.josa("물리학1", "을", "를")).isEqualTo("물리학1을");
		assertThat("물리학1" + FallbackGuidelines.josa("물리학1", "과", "와")).isEqualTo("물리학1과");
		for (String digit : List.of("0", "1", "3", "6", "7", "8")) {
			assertThat(FallbackGuidelines.josa("과목" + digit, "을", "를")).as(digit).isEqualTo("을");
		}
	}

	@Test
	void 로마_숫자와_영문자도_읽는_소리로_판단하고_모르면_둘_다_쓴다() {
		assertThat(FallbackGuidelines.josa("영어Ⅰ", "을", "를")).isEqualTo("을");
		assertThat(FallbackGuidelines.josa("미적분Ⅱ", "을", "를")).isEqualTo("를");
		assertThat(FallbackGuidelines.josa("AI 기초", "을", "를")).isEqualTo("를");
		assertThat(FallbackGuidelines.josa("AI", "을", "를")).isEqualTo("를");
		assertThat(FallbackGuidelines.josa("Python", "을", "를")).isEqualTo("을");
		assertThat(FallbackGuidelines.josa("생명과학(심화)", "을", "를")).isEqualTo("를");
		assertThat(FallbackGuidelines.josa("음악 ", "과", "와")).isEqualTo("과");
		assertThat(FallbackGuidelines.josa("C++", "을", "를")).isEqualTo("을(를)");
		assertThat(FallbackGuidelines.josa("", "을", "를")).isEqualTo("을(를)");
	}

	@Test
	void 고정_안내_이유_문장에는_로드맵_지정_여부를_쓰지_않는다() {
		for (GuidelineContext context : List.of(
				new GuidelineContext("공통수학2", "소프트웨어학과", "공학", null, null, null, null, null),
				new GuidelineContext("물리학1", "컴퓨터공학과", "공학", null, "CORE", 8, 12, 66.67),
				new GuidelineContext("미술", "컴퓨터공학과", "공학", null, "UNSPECIFIED", 1, 12, 8.33))) {
			assertThat(FallbackGuidelines.build(context)).allSatisfy(item ->
					assertThat(item.reason()).doesNotContain("로드맵", "조사 대학", "지정한 대학", "핵심 과목", "권장 과목"));
		}
	}

	@Test
	void 핵심_권장_과목은_학과_연결을_강하게_표현한다() {
		GuidelineContext core = new GuidelineContext("물리학1", "컴퓨터공학과", "공학", null, "CORE", 8, 12, 66.67);
		List<GuidelineSuggestion> suggestions = FallbackGuidelines.build(core);
		assertThat(suggestions.get(0).reason()).startsWith("컴퓨터공학과 공부의 바탕이 되는 과목이라");
		assertThat(suggestions.get(1).title()).isEqualTo("물리학1 내용을 컴퓨터공학과 전공 문제에 적용해 보기");
		assertThat(suggestions.get(1).points()).anySatisfy(point -> assertThat(point).startsWith("진로 연결: 컴퓨터공학과에서"));

		GuidelineContext recommended = new GuidelineContext("확률과 통계", "소프트웨어학과", "공학", null, "RECOMMENDED", 3, 6, 50.0);
		assertThat(FallbackGuidelines.build(recommended).get(1).title()).isEqualTo("확률과 통계 내용을 소프트웨어학과 전공 문제에 적용해 보기");
	}

	@Test
	void 로드맵에_없거나_구분없음인_과목은_과목_역량을_앞세우고_학과_연결은_가볍게() {
		for (GuidelineContext context : List.of(
				new GuidelineContext("공통수학2", "소프트웨어학과", "공학", null, null, null, null, null),
				new GuidelineContext("공통수학2", "소프트웨어학과", "공학", null, "UNSPECIFIED", 1, 6, 16.67))) {
			List<GuidelineSuggestion> suggestions = FallbackGuidelines.build(context);
			assertThat(suggestions.get(0).reason()).contains("공통수학2에서 키운 탐구 역량을 기록으로 남기는");
			assertThat(suggestions.get(1).title()).isEqualTo("공통수학2에서 키운 역량을 구체적으로 남기기");
			assertThat(suggestions.get(1).reason()).contains("겹치는 관심사만 가볍게");
			assertThat(suggestions).allSatisfy(item -> assertThat(item.title()).doesNotContain("잇는 탐구 주제"));
			// 조사: 소프트웨어학과 + 와
			assertThat(suggestions.get(1).points()).contains("진로 연결: 소프트웨어학과와 겹치는 관심사가 있으면 한 줄로 가볍게 덧붙이기");
		}
	}

	@Test
	void 프롬프트에_로드맵_반복_금지와_과목_유형별_연결_강도를_명시한다() {
		assertThat(ClaudeGuidelineAiClient.SYSTEM_PROMPT).contains(
				"reason에 로드맵 지정 여부나 지정 대학 수를 다시 쓰지 마라",
				"핵심·권장 과목이면 학과 전공과의 연결을 분명하고 강하게",
				"학과와 억지로 잇지 말고");
	}

	@Test
	void 희망_학과가_없으면_학과_없이_과목_중심_고정_안내() {
		when(goalService.getGoal()).thenReturn(null);
		draft(5L, null, "독서", DraftStatus.DRAFT);

		GuidelineSuggestionsResponse response = service.suggestForDraft("5");

		assertThat(ai.received.get(0).hasDepartment()).isFalse();
		assertThat(response.suggestions().get(0).reason()).startsWith("희망 학과가 아직 없어 과목 자체에 집중했어요.");
	}

	@Test
	void 초안이_없는_카드도_등록_과목으로_추천받는다_DB에는_만들지_않는다() {
		goalWithRoadmap();
		course(16L, 12L, "통합과학2");
		ai.result = Optional.of(List.of(suggestion("가"), suggestion("나"), suggestion("다")));

		GuidelineSuggestionsResponse response = service.suggestForSubject(new GuidelinePreviewRequest("1-2", null, "16"));

		assertThat(response.generatedBy()).isEqualTo("AI");
		assertThat(ai.received.get(0).subjectName()).isEqualTo("통합과학2");
		assertThat(ai.received.get(0).designationType()).isEqualTo("CORE");
		org.mockito.Mockito.verifyNoInteractions(draftRepository);
	}

	@Test
	void 초안_없는_추천도_과목명으로_로드맵을_찾는다() {
		goalWithRoadmap();
		CourseCatalog science = mock(CourseCatalog.class);
		when(science.getId()).thenReturn(12L);
		when(science.getName()).thenReturn("통합과학2");
		when(catalogRepository.findAllByOrderByIdAsc()).thenReturn(List.of(science));

		service.suggestForSubject(new GuidelinePreviewRequest("1-2", "통합 과학2", null));

		assertThat(ai.received.get(0).designationType()).isEqualTo("CORE");
	}

	@Test
	void 초안_없는_추천_입력이_틀리면_400_없는_과목이면_404() {
		ValidationException exception = assertThrows(ValidationException.class,
				() -> service.suggestForSubject(new GuidelinePreviewRequest("9-9", " ", null)));
		assertThat(exception.getFieldErrors()).isEqualTo(Map.of("semester", "학기를 선택하세요.", "subjectName", "과목명을 입력하세요."));

		when(studentCourseRepository.findById(999L)).thenReturn(Optional.empty());
		assertThrows(NotFoundException.class, () -> service.suggestForSubject(new GuidelinePreviewRequest("1-2", null, "999")));
	}

	@Test
	void 채택하면_guideline만_저장하고_4칸은_그대로() {
		RecordDraft draft = draft(5L, 16L, "통합과학2", DraftStatus.DRAFT);

		RecordDraftResponse response = service.adopt("5", new AdoptGuidelineRequest(" 실험 설계 깊게 파기 ", "이유: ...\n- 예시"));

		assertThat(response.guidelineTitle()).isEqualTo("실험 설계 깊게 파기");
		assertThat(response.guidelineDetail()).isEqualTo("이유: ...\n- 예시");
		assertThat(draft.getMotive()).isEqualTo("동기");
		assertThat(draft.getProcess()).isEqualTo("과정");
		assertThat(draft.getStatus()).isEqualTo(DraftStatus.DRAFT);
	}

	@Test
	void 제출했거나_확인된_세특에는_채택_불가_제목이_없으면_400_없는_초안은_404() {
		draft(5L, 16L, "통합과학2", DraftStatus.SUBMITTED);
		assertThrows(ValidationException.class, () -> service.adopt("5", new AdoptGuidelineRequest("방향", null)));
		draft(6L, 16L, "통합과학2", DraftStatus.CONFIRMED);
		assertThrows(ValidationException.class, () -> service.adopt("6", new AdoptGuidelineRequest("방향", null)));

		draft(7L, 16L, "통합과학2", DraftStatus.REVISION_REQUESTED);
		ValidationException blank = assertThrows(ValidationException.class, () -> service.adopt("7", new AdoptGuidelineRequest("  ", null)));
		assertThat(blank.getFieldErrors()).containsKey("title");

		when(draftRepository.findById(404L)).thenReturn(Optional.empty());
		assertThrows(NotFoundException.class, () -> service.adopt("404", new AdoptGuidelineRequest("방향", null)));
		assertThrows(NotFoundException.class, () -> service.suggestForDraft("abc"));
	}

}
