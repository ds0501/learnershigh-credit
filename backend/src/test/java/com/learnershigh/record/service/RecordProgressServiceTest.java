package com.learnershigh.record.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.learnershigh.common.DemoStudent;
import com.learnershigh.credit.entity.DepartmentSubject;
import com.learnershigh.credit.entity.StudentCourse;
import com.learnershigh.credit.repository.CourseCatalogRepository;
import com.learnershigh.credit.repository.DepartmentSubjectRepository;
import com.learnershigh.credit.repository.StudentCourseRepository;
import com.learnershigh.goal.dto.StudentGoalResponse;
import com.learnershigh.goal.service.StudentGoalService;
import com.learnershigh.record.dto.RecordDraftCardResponse;
import com.learnershigh.record.dto.RecordDraftListResponse;
import com.learnershigh.record.dto.RecordProgressResponse;
import com.learnershigh.record.dto.RecordProgressResponse.StageState;
import com.learnershigh.record.entity.DraftContent;
import com.learnershigh.record.entity.DraftSource;
import com.learnershigh.record.entity.DraftStatus;
import com.learnershigh.record.entity.RecordDraft;
import com.learnershigh.record.repository.RecordDraftRepository;

// 세특 진행 현황판: 단계 상태는 기존 데이터(방향 채택 여부, 초안 상태)에서 계산한다
@ExtendWith(MockitoExtension.class)
class RecordProgressServiceTest {

	@Mock
	private RecordDraftService draftService;

	@Mock
	private RecordDraftRepository draftRepository;

	@Mock
	private StudentCourseRepository studentCourseRepository;

	@Mock
	private StudentGoalService goalService;

	@Mock
	private DepartmentSubjectRepository departmentSubjectRepository;

	@Mock
	private CourseCatalogRepository catalogRepository;

	private RecordProgressService service;

	@BeforeEach
	void setUp() {
		service = new RecordProgressService(draftService, draftRepository, studentCourseRepository, goalService,
				new SubjectRoadmapFinder(departmentSubjectRepository, catalogRepository));
	}

	private static List<String> states(List<StageState> stages) {
		return stages.stream().map(StageState::state).toList();
	}

	@Test
	void 단계는_방향_선택_활동_기록_점검_제출이고_활동_기록_점검은_준비_중() {
		assertThat(RecordProgressService.STAGES).extracting(RecordProgressResponse.StageInfo::label)
				.containsExactly("방향 선택", "활동", "기록", "점검", "제출");
		assertThat(RecordProgressService.STAGES).extracting(RecordProgressResponse.StageInfo::available)
				.containsExactly(true, false, false, false, true);
	}

	@Test
	void 방향_선택은_채택한_방향이_있으면_완료_제출은_제출_또는_확인_완료면_완료() {
		assertThat(states(RecordProgressService.stagesOf("NONE", null, false)))
				.containsExactly("TODO", "PREPARING", "PREPARING", "PREPARING", "TODO");
		assertThat(states(RecordProgressService.stagesOf("DRAFT", "NEW", true)))
				.containsExactly("DONE", "PREPARING", "PREPARING", "PREPARING", "TODO");
		assertThat(states(RecordProgressService.stagesOf("SUBMITTED", "NEW", true)))
				.containsExactly("DONE", "PREPARING", "PREPARING", "PREPARING", "DONE");
		assertThat(states(RecordProgressService.stagesOf("REVISION_REQUESTED", "NEW", true)))
				.containsExactly("DONE", "PREPARING", "PREPARING", "PREPARING", "TODO");
		assertThat(states(RecordProgressService.stagesOf("CONFIRMED", "NEW", false)))
				.containsExactly("TODO", "PREPARING", "PREPARING", "PREPARING", "DONE");
		// 과거 기록은 방향 선택 해당 없음, 제출 완료
		assertThat(states(RecordProgressService.stagesOf("CONFIRMED", "PAST", false)))
				.containsExactly("SKIPPED", "PREPARING", "PREPARING", "PREPARING", "DONE");
	}

	@Test
	void 학기의_모든_과목_카드에_단계와_로드맵_핵심_권장_배지를_붙인다() {
		RecordDraftCardResponse science = new RecordDraftCardResponse("5", "1-2", "통합과학2", "16", "NEW", "SUBMITTED", LocalDateTime.of(2026, 11, 20, 9, 0));
		RecordDraftCardResponse math = new RecordDraftCardResponse(null, "1-2", "공통수학2", "12", null, "NONE", null);
		RecordDraftCardResponse music = new RecordDraftCardResponse("6", "1-2", "음악", "19", "NEW", "DRAFT", LocalDateTime.of(2026, 11, 21, 9, 0));
		RecordDraftCardResponse reading = new RecordDraftCardResponse("7", "1-2", "독서", null, "PAST", "CONFIRMED", LocalDateTime.of(2026, 11, 22, 9, 0));
		when(draftService.list("1-2")).thenReturn(new RecordDraftListResponse("1-2", List.of(science, math, music, reading)));

		RecordDraft scienceDraft = draft(5L, "통합과학2", 16L, DraftSource.NEW, DraftStatus.SUBMITTED, "실험 설계 깊게 파기");
		RecordDraft musicDraft = draft(6L, "음악", 19L, DraftSource.NEW, DraftStatus.DRAFT, null);
		RecordDraft readingDraft = draft(7L, "독서", null, DraftSource.PAST, DraftStatus.CONFIRMED, null);
		when(draftRepository.findByStudentIdAndSemesterOrderByIdAsc(DemoStudent.ID, "1-2")).thenReturn(List.of(scienceDraft, musicDraft, readingDraft));
		List<StudentCourse> courses = List.of(course(16L, 112L), course(12L, 104L), course(19L, 123L));
		when(studentCourseRepository.findByStudentIdAndGradeYearAndTermOrderByIdAsc(DemoStudent.ID, 1, 2)).thenReturn(courses);

		when(goalService.getGoal()).thenReturn(
				new StudentGoalResponse(new StudentGoalResponse.GoalDepartment("26", "컴퓨터공학과", "공학"), null));
		List<DepartmentSubject> roadmap = List.of(roadmap(112L, "CORE"), roadmap(104L, "RECOMMENDED"), roadmap(123L, "UNSPECIFIED"));
		when(departmentSubjectRepository.findByDepartmentIdOrderByRatioPercentDesc(26L)).thenReturn(roadmap);

		RecordProgressResponse response = service.progress("1-2");

		assertThat(response.semester()).isEqualTo("1-2");
		assertThat(response.items()).extracting(item -> item.card().subjectName()).containsExactly("통합과학2", "공통수학2", "음악", "독서");
		RecordProgressResponse.Item first = response.items().get(0);
		assertThat(first.roadmapDesignation()).isEqualTo("CORE");
		assertThat(first.directionSelected()).isTrue();
		assertThat(states(first.stages())).containsExactly("DONE", "PREPARING", "PREPARING", "PREPARING", "DONE");
		assertThat(first.doneCount()).isEqualTo(2);
		assertThat(response.items().get(1).roadmapDesignation()).isEqualTo("RECOMMENDED");
		assertThat(response.items().get(1).doneCount()).isZero();
		// 구분없음(UNSPECIFIED)은 배지로 강조하지 않는다
		assertThat(response.items().get(2).roadmapDesignation()).isNull();
		assertThat(response.items().get(2).directionSelected()).isFalse();
		assertThat(states(response.items().get(3).stages())).containsExactly("SKIPPED", "PREPARING", "PREPARING", "PREPARING", "DONE");
	}

	@Test
	void 희망_학과가_없으면_배지_없이_단계만() {
		RecordDraftCardResponse math = new RecordDraftCardResponse(null, "1-2", "공통수학2", "12", null, "NONE", null);
		when(draftService.list("1-2")).thenReturn(new RecordDraftListResponse("1-2", List.of(math)));
		when(draftRepository.findByStudentIdAndSemesterOrderByIdAsc(DemoStudent.ID, "1-2")).thenReturn(List.of());
		List<StudentCourse> courses = List.of(course(12L, 104L));
		when(studentCourseRepository.findByStudentIdAndGradeYearAndTermOrderByIdAsc(DemoStudent.ID, 1, 2)).thenReturn(courses);
		when(goalService.getGoal()).thenReturn(null);

		RecordProgressResponse.Item item = service.progress("1-2").items().get(0);

		assertThat(item.roadmapDesignation()).isNull();
		assertThat(states(item.stages())).containsExactly("TODO", "PREPARING", "PREPARING", "PREPARING", "TODO");
	}

	private static RecordDraft draft(long id, String subjectName, Long courseId, DraftSource source, DraftStatus status, String guidelineTitle) {
		RecordDraft draft = RecordDraft.create(DemoStudent.ID, "1-2", subjectName, courseId, source,
				new DraftContent("", "", "", "", guidelineTitle, null), LocalDateTime.of(2026, 11, 1, 9, 0));
		ReflectionTestUtils.setField(draft, "id", id);
		ReflectionTestUtils.setField(draft, "status", status);
		return draft;
	}

	private static StudentCourse course(long id, long catalogId) {
		StudentCourse course = mock(StudentCourse.class);
		lenient().when(course.getId()).thenReturn(id);
		lenient().when(course.getCatalogId()).thenReturn(catalogId);
		return course;
	}

	private static DepartmentSubject roadmap(long catalogId, String designation) {
		DepartmentSubject subject = mock(DepartmentSubject.class);
		lenient().when(subject.getCatalogId()).thenReturn(catalogId);
		lenient().when(subject.getDesignationType()).thenReturn(designation);
		return subject;
	}

}
