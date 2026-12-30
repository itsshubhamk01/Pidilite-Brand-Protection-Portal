package com.caseportal.repository;

import com.caseportal.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByCaseRecordIdOrderByCreatedDateDesc(Long caseId);
}
