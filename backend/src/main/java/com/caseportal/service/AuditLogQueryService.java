package com.caseportal.service;

import com.caseportal.entity.AuditLog;
import com.caseportal.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditLogQueryService {

    private final AuditLogRepository auditLogRepository;

    public List<AuditLog> forCase(Long caseId) {
        return auditLogRepository.findByCaseRecordIdOrderByCreatedDateDesc(caseId);
    }
}
