package com.caseportal.repository;

import com.caseportal.entity.CaseDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaseDocumentRepository extends JpaRepository<CaseDocument, Long> {
    List<CaseDocument> findByCaseRecordIdOrderByUploadDateDesc(Long caseId);
}
