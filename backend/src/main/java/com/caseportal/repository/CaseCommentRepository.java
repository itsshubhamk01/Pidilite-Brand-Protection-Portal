package com.caseportal.repository;

import com.caseportal.entity.CaseComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaseCommentRepository extends JpaRepository<CaseComment, Long> {
    List<CaseComment> findByCaseRecordIdOrderByCreatedDateDesc(Long caseId);
}
