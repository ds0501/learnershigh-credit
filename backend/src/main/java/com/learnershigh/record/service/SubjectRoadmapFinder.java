package com.learnershigh.record.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.learnershigh.credit.entity.CourseCatalog;
import com.learnershigh.credit.entity.DepartmentSubject;
import com.learnershigh.credit.repository.CourseCatalogRepository;
import com.learnershigh.credit.repository.DepartmentSubjectRepository;

// 희망 학과 로드맵(credit_department_subject)에서 과목의 지정(핵심/권장/구분없음)을 찾는다.
// 과목은 등록 과목의 표준 과목 ID로, 없으면 과목명(공백·대소문자 무시)으로 표준 과목을 찾아 맞춘다.
// 한 학과의 로드맵을 한 번 읽어 여러 과목에 쓴다(세특 방향 추천, 세특 진행 현황판)
@Component
public class SubjectRoadmapFinder {

	private final DepartmentSubjectRepository departmentSubjectRepository;
	private final CourseCatalogRepository catalogRepository;

	public SubjectRoadmapFinder(DepartmentSubjectRepository departmentSubjectRepository, CourseCatalogRepository catalogRepository) {
		this.departmentSubjectRepository = departmentSubjectRepository;
		this.catalogRepository = catalogRepository;
	}

	public Index forDepartment(Long departmentId) {
		return new Index(departmentSubjectRepository.findByDepartmentIdOrderByRatioPercentDesc(departmentId));
	}

	public final class Index {

		private final List<DepartmentSubject> subjects;
		// 과목명으로 찾을 때만 한 번 읽는다
		private List<CourseCatalog> catalogs;

		private Index(List<DepartmentSubject> subjects) {
			this.subjects = subjects;
		}

		public Optional<DepartmentSubject> find(Long catalogId, String subjectName) {
			Long id = catalogId != null ? catalogId : catalogIdByName(subjectName);
			if (id == null) {
				return Optional.empty();
			}
			return subjects.stream().filter(subject -> id.equals(subject.getCatalogId())).findFirst();
		}

		private Long catalogIdByName(String subjectName) {
			if (catalogs == null) {
				catalogs = catalogRepository.findAllByOrderByIdAsc();
			}
			String normalized = normalize(subjectName);
			return catalogs.stream()
					.filter(catalog -> normalize(catalog.getName()).equals(normalized))
					.map(CourseCatalog::getId)
					.findFirst()
					.orElse(null);
		}

	}

	static String normalize(String name) {
		return name == null ? "" : name.replaceAll("\\s+", "").toLowerCase();
	}

}
