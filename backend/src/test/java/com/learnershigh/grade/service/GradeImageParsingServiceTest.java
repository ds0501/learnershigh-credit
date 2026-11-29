package com.learnershigh.grade.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

// GradeImageParsingService의 OCR 텍스트 파싱만 검증한다(실제 tesseract 호출 없이, 캡처한 실제 OCR 결과 문자열을 입력값으로 씀).
// 아래 텍스트는 docs/references의 실제 성적표 이미지를 tesseract(kor+eng)로 OCR한 그대로의 결과다(로컬 전용 원본 이미지는 커밋 안 함, docs/PROGRESS.md 참고).
// OCR이 글자를 많이 틀리지만(괄호·숫자 깨짐, 교과명 오인식) 이 테스트가 보장하는 건 "학기 배정이 정확한지"와 "깨끗하게 읽힌 과목은 값이 정확한지"다.
class GradeImageParsingServiceTest {

	private final GradeImageParsingService service = new GradeImageParsingService("tesseract", "/opt/homebrew/share/tessdata");

	private static final String REAL_OCR_TEXT = """
			[2학년]

			a         a         3    원점수/과목평균     성취도      a
			학기              교과                        과목                 wat | (요준편차)              (수강자수 | 자부
			국어                        독서                                      5               84/71.2(14.6)                80251)                    3
			수학                  수학 ｌ                           4           93/56.4(23.8)            A(251)               2
			영어                     영어 |                               5             78/72.5(18.1)              c(251)                 4
			회(역        덕
			허 히 AVENE | 이그 기이                                3               88/61.7(22.9)                BQ251)                    3
			1       과학                    화학 |                               3             95/58.3(20.4)              A(124)                 1
			과학                    생명과학 |                         3             81/66.9(16.2)              B(251)                 3
			a lawn.    중국어 |                            3             90/60.4(24.7)               AQ1)                  2
			06    한문 1                           2           86/54,1(21.5)            20251)               3
			국어                        문학                                      5               89/73.6(16.8)                B(251)                    3
			수학                    수학                              4            94/59.8(22.1)              A(251)                 2
			영어          영어 독해와 작문        5      82/69.4(20.3)       80251)        4
			회(역        덕
			a AVENE | oo                            3             91/66.2(19.8)              AQ51)                 2
			2       과학                    화학 |                               3             87/60.5(18.9)              B(124)                 3
			과학                    생명과학 |                         3             92/63.107.2)              A(251)                 2
			a lawn.    중국어 |                            3             79/61.9(19.6)               0091)                  4
			기술ㆍ가정/제2외 | os
			국어/한문/교양       한문 |                               2            95/57.3(18.8)              A(251)                 1
			이수단위 합계                             56
			""";

	@Test
	void recognizesMostRowsWithCorrectTermAssignment() {
		GradeParseResult result = service.parseOcrText(REAL_OCR_TEXT);

		// 16행 중 생명과학Ⅰ(2학기)은 OCR이 "63.1(17.2)"의 괄호를 통째로 날려("63.107.2)") 정규식이 매치하지 못해 15행만 인식된다
		assertThat(result.lines()).hasSize(15);
		assertThat(result.lines()).allSatisfy(line -> assertThat(line.gradeYear()).isEqualTo(2));

		// 세로 병합된 "학기" 칸 숫자가 중간 행에 섞여 나와도(또는 아예 안 보여도) 학기 배정이 정확해야 한다
		assertThat(result.lines().stream().filter(line -> line.term() == 1)).hasSize(8);
		assertThat(result.lines().stream().filter(line -> line.term() == 2)).hasSize(7);
	}

	@Test
	void firstRowOfEachTermIsReadCleanly() {
		GradeParseResult result = service.parseOcrText(REAL_OCR_TEXT);

		ParsedGradeLine firstTermFirstRow = result.lines().get(0);
		assertThat(firstTermFirstRow.term()).isEqualTo(1);
		assertThat(firstTermFirstRow.subjectName()).isEqualTo("독서");
		assertThat(firstTermFirstRow.rawScore()).isEqualTo(84);

		// "국어"로 다시 시작하는 "문학" 행에서 학기가 1 -> 2로 정확히 넘어가야 한다(학기 숫자 신호가 전혀 없었던 상태에서)
		ParsedGradeLine secondTermFirstRow = result.lines().stream()
				.filter(line -> line.subjectName().equals("문학"))
				.findFirst().orElseThrow();
		assertThat(secondTermFirstRow.term()).isEqualTo(2);
		assertThat(secondTermFirstRow.rawScore()).isEqualTo(89);
	}

	@Test
	void normalizesCommaMisreadAsDecimalPoint() {
		// "86/54,1(21.5)"처럼 소수점을 쉼표로 잘못 읽은 경우도 54.1로 정상 변환돼야 한다
		GradeParseResult result = service.parseOcrText(REAL_OCR_TEXT);

		ParsedGradeLine hanmun = result.lines().stream()
				.filter(line -> line.term() == 1 && line.rawScore() == 86)
				.findFirst().orElseThrow();
		assertThat(hanmun.subjectAverage()).isEqualByComparingTo("54.1");
	}

}
