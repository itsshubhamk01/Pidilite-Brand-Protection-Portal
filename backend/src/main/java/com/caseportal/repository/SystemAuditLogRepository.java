package com.caseportal.repository;
import com.caseportal.entity.SystemAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SystemAuditLogRepository extends JpaRepository<SystemAuditLog, Long> {
    java.util.List<SystemAuditLog> findTop100ByEntityTypeAndEntityIdOrderByCreatedDateDesc(String entityType,String entityId);
    Page<SystemAuditLog> findAllByOrderByCreatedDateDesc(Pageable pageable);
}
