package com.caseportal.service;

import com.caseportal.entity.AuditLog;
import com.caseportal.entity.CaseRecord;
import com.caseportal.entity.User;
import com.caseportal.entity.enums.AuditAction;
import com.caseportal.entity.enums.Stage;
import com.caseportal.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Writes append-only, human-readable audit entries (FR-15). Every
 * meaningful state change in CaseService funnels through here so the
 * audit trail is always complete and consistently shaped - the RBAC-aware
 * chatbot (FR-19) reads from this same table.
 */
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public void record(CaseRecord caseRecord, User actor, AuditAction action,
                        String fieldName, String oldValue, String newValue, Stage stage) {
        AuditLog log = AuditLog.builder()
                .caseRecord(caseRecord)
                .actor(actor)
                .action(action)
                .fieldName(fieldName)
                .oldValue(oldValue)
                .newValue(newValue)
                .stage(stage)
                .build();
        auditLogRepository.save(log);
    }

    public void record(CaseRecord caseRecord, User actor, AuditAction action, String newValue) {
        record(caseRecord, actor, action, null, null, newValue, null);
    }
}
