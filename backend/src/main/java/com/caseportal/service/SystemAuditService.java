package com.caseportal.service;

import com.caseportal.entity.SystemAuditLog;
import com.caseportal.entity.User;
import com.caseportal.repository.SystemAuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class SystemAuditService {
    private final SystemAuditLogRepository repo;
    public void record(User actor, String action, String entityType, String entityId, String summary) {
        repo.save(SystemAuditLog.builder().actor(actor).action(action).entityType(entityType)
                .entityId(entityId).summary(summary).build());
    }
}
