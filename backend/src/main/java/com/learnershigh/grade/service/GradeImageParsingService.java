package com.learnershigh.grade.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.learnershigh.common.exception.ValidationException;

// 나이스 성적표 이미지(JPEG·PNG) OCR 텍스트 추출과 파싱.
// OCR은 시스템 tesseract 실행 파일을 ProcessBuilder로 직접 호출한다(brew install tesseract tesseract-lang 필요).
// Tess4J(JNA 바인딩)로도 시도했으나 이 머신의 tesseract 5.5.5 Apple Silicon bottle 조합에서 이미지를 깨뜨려 읽는 문제가 있어(같은 파일을
// CLI로 돌리면 정상, Tess4J로 돌리면 항상 깨짐 — Spring 유무와 무관하게 재현됨) CLI 직접 호출로 바꿨다(PROGRESS.md 참고).
//
// 표의 과목명·단위수·원점수/평균(편차)·석차등급 줄 모양은 GradePdfParsingService와 같은 패턴(GROUP_LABEL, SUBJECT_LINE 등)을 그대로 재사용한다.
// 다만 "학기" 칸은 8개 과목 행에 걸친 세로 병합 칸이라 PDF 텍스트 추출에서는 그 값이 줄 하나로 한 번만 나오는 반면(TERM_ONLY로 인식),
// OCR은 글자를 보이는 위치 그대로 읽어서 그 숫자가 병합 칸 한가운데(보통 블록 중간 행)의 과목 데이터 줄 맨 앞에 섞여 나온다.
// 그래서 1) 과목 데이터 줄 맨 앞에 붙은 학기 숫자를 떼어내 반영하고(LEADING_TERM_DIGIT),
// 2) 그 숫자가 나오기 전의 앞쪽 행들은 "국어"로 다시 시작하는 과목 행이 나오면 새 학기 블록이 시작된 것으로 보고 학기를 1로 시작해 다음 블록에서 2로 넘긴다(나이스 성적표는 항상 1학기 과목을 먼저 나열하고, 학기 블록은 국어로 시작한다는 전제).
@Service
public class GradeImageParsingService {

	// 과목 행 맨 앞에 학기 숫자가 섞여 나오는 경우("1       과학    화학 I ..."). 단독 줄(TERM_ONLY)과 달리 뒤에 다른 내용이 더 있다
	private static final Pattern LEADING_TERM_DIGIT = Pattern.compile("^([12])\\s+(?=\\S)");

	// 같은 학기 블록(국어로 시작)에서 이 개수 이상 과목을 인식한 뒤에 다시 "국어"가 나오면 다음 학기로 넘긴 것으로 본다
	private static final int MIN_ROWS_BEFORE_BLOCK_RESTART = 4;

	private static final long OCR_TIMEOUT_SECONDS = 30;

	private final String tesseractPath;
	private final String tessdataPath;

	public GradeImageParsingService(
			@Value("${grade.ocr.tesseract-path}") String tesseractPath,
			@Value("${grade.ocr.tessdata-path}") String tessdataPath) {
		this.tesseractPath = tesseractPath;
		this.tessdataPath = tessdataPath;
	}

	public GradeParseResult parse(byte[] imageBytes, String fileExtension) {
		Path tempFile;
		try {
			tempFile = Files.createTempFile("grade-upload-", fileExtension);
			Files.write(tempFile, imageBytes);
		} catch (IOException exception) {
			throw new ValidationException("입력값을 확인하세요.", Map.of("file", "이미지 파일을 읽을 수 없습니다."));
		}

		try {
			return parseOcrText(runTesseract(tempFile));
		} finally {
			try {
				Files.deleteIfExists(tempFile);
			} catch (IOException ignored) {
				// 임시 파일 정리 실패는 업로드 결과에 영향 없음
			}
		}
	}

	private String runTesseract(Path imageFile) {
		ProcessBuilder processBuilder = new ProcessBuilder(
				tesseractPath, imageFile.toString(), "-", "-l", "kor+eng", "--tessdata-dir", tessdataPath);
		// stderr(경고 문구 등)를 그대로 두면 파이프가 가득 찼을 때 프로세스가 멈춰 데드락이 날 수 있어 버린다
		processBuilder.redirectError(ProcessBuilder.Redirect.DISCARD);

		Process process;
		String text;
		try {
			process = processBuilder.start();
			text = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
		} catch (IOException exception) {
			throw new ValidationException("입력값을 확인하세요.", Map.of("file", "이미지에서 텍스트를 인식하지 못했습니다."));
		}

		boolean finished;
		try {
			finished = process.waitFor(OCR_TIMEOUT_SECONDS, TimeUnit.SECONDS);
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new ValidationException("입력값을 확인하세요.", Map.of("file", "이미지에서 텍스트를 인식하지 못했습니다."));
		}
		if (!finished) {
			process.destroyForcibly();
			throw new ValidationException("입력값을 확인하세요.", Map.of("file", "이미지 인식이 제한 시간 안에 끝나지 않았습니다."));
		}
		if (process.exitValue() != 0) {
			throw new ValidationException("입력값을 확인하세요.", Map.of("file", "이미지에서 텍스트를 인식하지 못했습니다."));
		}
		return text;
	}

	// OCR 텍스트 파싱만 떼어 테스트하기 위해 분리해 둔다(실제 OCR 호출 없이 캡처한 OCR 결과 문자열로 검증)
	GradeParseResult parseOcrText(String text) {
		List<ParsedGradeLine> lines = new ArrayList<>();
		int failedCount = 0;
		Integer currentYear = null;
		Integer currentTerm = null;
		int rowsInCurrentTerm = 0;

		// Tesseract가 소수점을 쉼표로 잘못 읽는 경우가 있어("54,1" → "54.1") 숫자 사이 쉼표만 마침표로 바꿔 둔다
		String normalized = text.replaceAll("(?<=\\d),(?=\\d)", ".");

		for (String rawLine : normalized.split("\\r?\\n")) {
			String line = rawLine.trim();
			if (line.isEmpty()) {
				continue;
			}

			Matcher header = GradePdfParsingService.SEMESTER_HEADER.matcher(line);
			if (header.find()) {
				currentYear = Integer.valueOf(header.group(1));
				currentTerm = Integer.valueOf(header.group(2));
				rowsInCurrentTerm = 0;
				continue;
			}

			Matcher yearOnly = GradePdfParsingService.GRADE_YEAR_ONLY.matcher(line);
			if (yearOnly.matches()) {
				currentYear = Integer.valueOf(yearOnly.group(1));
				currentTerm = null;
				rowsInCurrentTerm = 0;
				continue;
			}

			if (currentYear != null && GradePdfParsingService.TERM_ONLY.matcher(line).matches()) {
				currentTerm = Integer.valueOf(line);
				rowsInCurrentTerm = 0;
				continue;
			}

			String withoutLeadingTerm = line;
			boolean explicitTermSignal = false;
			Matcher leadingTerm = LEADING_TERM_DIGIT.matcher(line);
			if (currentYear != null && leadingTerm.find()) {
				currentTerm = Integer.valueOf(leadingTerm.group(1));
				withoutLeadingTerm = line.substring(leadingTerm.end());
				explicitTermSignal = true;
			}

			Matcher groupLabel = GradePdfParsingService.GROUP_LABEL.matcher(withoutLeadingTerm);
			String matchedGroupLabel = groupLabel.find() ? groupLabel.group(1) : null;
			String withoutGroupLabel = GradePdfParsingService.GROUP_LABEL.matcher(withoutLeadingTerm).replaceFirst("");

			if (currentYear != null && !explicitTermSignal && "국어".equals(matchedGroupLabel)) {
				if (currentTerm == null) {
					currentTerm = 1;
				} else if (rowsInCurrentTerm >= MIN_ROWS_BEFORE_BLOCK_RESTART) {
					currentTerm = currentTerm == 1 ? 2 : currentTerm;
					rowsInCurrentTerm = 0;
				}
			} else if (currentYear != null && currentTerm == null) {
				// 아직 학기 신호가 없는데 과목 데이터로 보이는 줄이 나오면 성적표는 1학기부터 나열되므로 1학기로 간주한다
				currentTerm = 1;
			}

			Matcher subject = GradePdfParsingService.SUBJECT_LINE.matcher(withoutGroupLabel);
			if (!subject.matches() || currentYear == null || currentTerm == null) {
				continue;
			}

			String prefix = subject.group("prefix").trim();
			String title = GradePdfParsingService.TRAILING_UNIT_COUNT.matcher(prefix).replaceFirst("").trim();
			if (title.isEmpty()) {
				failedCount++;
				continue;
			}

			try {
				lines.add(new ParsedGradeLine(
						currentYear,
						currentTerm,
						title,
						Integer.valueOf(subject.group("raw")),
						new BigDecimal(subject.group("avg")),
						new BigDecimal(subject.group("std")),
						Integer.valueOf(subject.group("grade"))));
				rowsInCurrentTerm++;
			} catch (NumberFormatException exception) {
				failedCount++;
			}
		}

		return new GradeParseResult(lines, failedCount);
	}

}
