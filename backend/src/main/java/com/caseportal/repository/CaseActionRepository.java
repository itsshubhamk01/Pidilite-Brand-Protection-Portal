package com.caseportal.repository;

import com.caseportal.entity.CaseAction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaseActionRepository extends JpaRepository<CaseAction, Long> {
    List<CaseAction> findByCaseRecordIdOrderByPerformedDateDesc(Long caseId);
    long countByCaseRecordId(Long caseId);
}
