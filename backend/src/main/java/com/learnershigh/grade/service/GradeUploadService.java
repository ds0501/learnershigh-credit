package com.learnershigh.grade.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.learnershigh.common.DemoStudent;
import com.learnershigh.common.exception.ValidationException;
import com.learnershigh.grade.dto.GradeRecordResponse;
import com.learnershigh.grade.dto.GradeUploadResponse;
import com.learnershigh.grade.entity.GradeRecord;
import com.learnershigh.grade.entity.GradeUpload;
import com.learnershigh.grade.repository.GradeRecordRepository;
import com.learnershigh.grade.repository.GradeUploadRepository;

// 나이스 성적표 PDF·이미지(JPEG·PNG) 업로드 처리. 파일은 파싱 후 버리고 메타만 grade_upload에 남긴다
@Service
public class GradeUploadService {

	private final GradePdfParsingService pdfParsingService;
	private final GradeImageParsingService imageParsingService;
	private final GradeRecordRepository gradeRecordRepository;
	private final GradeUploadRepository gradeUploadRepository;
	private final GradeCreditSyncService creditSyncService;

	public GradeUploadService(
			GradePdfParsingService pdfParsingService,
			GradeImageParsingService imageParsingService,
			GradeRecordRepository gradeRecordRepository,
			GradeUploadRepository gradeUploadRepository,
			GradeCreditSyncService creditSyncService) {
		this.pdfParsingService = pdfParsingService;
		this.imageParsingService = imageParsingService;
		this.gradeRecordRepository = gradeRecordRepository;
		this.gradeUploadRepository = gradeUploadRepository;
		this.creditSyncService = creditSyncService;
	}

	@Transactional
	public GradeUploadResponse upload(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new ValidationException("입력값을 확인하세요.", Map.of("file", "PDF 또는 이미지(JPG, PNG) 파일을 선택하세요."));
		}

		GradeParseResult parsed;
		if (isPdf(file)) {
			try {
				parsed = pdfParsingService.parse(file.getBytes());
			} catch (IOException exception) {
				throw new ValidationException("입력값을 확인하세요.", Map.of("file", "PDF 파일을 읽을 수 없습니다."));
			}
		} else if (isImage(file)) {
			byte[] bytes;
			try {
				bytes = file.getBytes();
			} catch (IOException exception) {
				throw new ValidationException("입력값을 확인하세요.", Map.of("file", "이미지 파일을 읽을 수 없습니다."));
			}
			parsed = imageParsingService.parse(bytes, resolveImageExtension(file, bytes));
		} else {
			throw new ValidationException("입력값을 확인하세요.", Map.of("file", "PDF 또는 이미지(JPG, PNG) 파일만 업로드할 수 있습니다."));
		}

		GradeUpload upload = gradeUploadRepository.save(new GradeUpload(
				DemoStudent.ID, file.getOriginalFilename(), LocalDateTime.now(), parsed.lines().size(), parsed.failedCount()));

		List<GradeRecordResponse> responses = new ArrayList<>();
		for (ParsedGradeLine line : parsed.lines()) {
			GradeRecord record = gradeRecordRepository
					.findByStudentIdAndGradeYearAndTermAndSubjectName(DemoStudent.ID, line.gradeYear(), line.term(), line.subjectName())
					.orElse(null);
			if (record == null) {
				// source="PDF"는 "직접 입력"(MANUAL)과 구분하는 값이라 이미지 업로드도 그대로 쓴다(파일 형식이 아니라 업로드 여부를 뜻함)
				record = new GradeRecord(
						DemoStudent.ID, line.gradeYear(), line.term(), line.subjectName(),
						line.rawScore(), line.subjectAverage(), line.stdDev(), line.gradeLevel(), "PDF", upload.getId());
			} else {
				record.upsertFromParsed(line.rawScore(), line.subjectAverage(), line.stdDev(), line.gradeLevel(), upload.getId());
			}
			creditSyncService.sync(record);
			responses.add(GradeRecordResponse.from(gradeRecordRepository.save(record)));
		}

		return new GradeUploadResponse(String.valueOf(upload.getId()), parsed.lines().size(), parsed.failedCount(), responses);
	}

	// 브라우저가 content-type을 안 보내는 경우가 있어 파일 확장자도 같이 본다
	private boolean isPdf(MultipartFile file) {
		return "application/pdf".equalsIgnoreCase(file.getContentType()) || hasExtension(file, ".pdf");
	}

	private boolean isImage(MultipartFile file) {
		String contentType = file.getContentType();
		boolean imageContentType = contentType != null
				&& (contentType.equalsIgnoreCase("image/jpeg") || contentType.equalsIgnoreCase("image/jpg") || contentType.equalsIgnoreCase("image/png"));
		return imageContentType || hasExtension(file, ".jpg") || hasExtension(file, ".jpeg") || hasExtension(file, ".png");
	}

	private boolean hasExtension(MultipartFile file, String extension) {
		String filename = file.getOriginalFilename();
		return filename != null && filename.toLowerCase(Locale.ROOT).endsWith(extension);
	}

	// Tess4J(leptonica)는 임시 파일 확장자로 이미지 포맷을 판단하므로 실제 인코딩과 맞는 확장자를 골라줘야 한다
	private String resolveImageExtension(MultipartFile file, byte[] bytes) {
		String contentType = file.getContentType();
		if ("image/png".equalsIgnoreCase(contentType)) {
			return ".png";
		}
		if ("image/jpeg".equalsIgnoreCase(contentType) || "image/jpg".equalsIgnoreCase(contentType)) {
			return ".jpg";
		}
		if (hasExtension(file, ".png")) {
			return ".png";
		}
		if (hasExtension(file, ".jpg") || hasExtension(file, ".jpeg")) {
			return ".jpg";
		}
		// content-type·파일명 모두 애매하면 매직 바이트로 판단한다
		if (bytes.length >= 8
				&& bytes[0] == (byte) 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4E && bytes[3] == 0x47) {
			return ".png";
		}
		return ".jpg";
	}

}
