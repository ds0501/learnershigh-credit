package com.learnershigh.record.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learnershigh.record.entity.RecordActivity;

public interface RecordActivityRepository extends JpaRepository<RecordActivity, Long> {

	List<RecordActivity> findByDraftIdOrderByIdAsc(Long draftId);

	List<RecordActivity> findByDraftIdIn(Collection<Long> draftIds);

	boolean existsByDraftIdAndSuggestionKey(Long draftId, String suggestionKey);

}
