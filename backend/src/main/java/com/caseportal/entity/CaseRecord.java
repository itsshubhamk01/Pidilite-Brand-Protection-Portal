package com.caseportal.entity;

import com.caseportal.entity.enums.*;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.time.LocalDateTime;

/**
 * The central Case entity. @Audited (Hibernate Envers) automatically
 * versions every change to this table into case_record_aud, giving us
 * FR-15 (audit trail) for free at the field level. We ALSO write explicit
 * business-meaning entries to audit_log (see AuditLog) for human-readable
 * "who did what" history shown in the UI / chatbot.
 */
@Entity
@Audited
@Table(name = "case_record")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "case_code", nullable = false, unique = true)
    private String caseCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CaseCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "original_category", nullable = false)
    private CaseCategory originalCategory;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CaseSource source;

    @Column(name = "external_reference_id")
    private String externalReferenceId;

    @Column(name = "api_correlation_id")
    private String apiCorrelationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CaseStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @JoinColumn(name = "current_owner_id")
    private User currentOwner;

    @Column(name = "current_queue", nullable = false)
    private String currentQueue;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "bypass_reason", columnDefinition = "TEXT")
    private String bypassReason;

    @Column(name = "transfer_reason", columnDefinition = "TEXT")
    private String transferReason;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "updated_date", nullable = false)
    private LocalDateTime updatedDate;

    @Column(name = "subcategory")
    private String subcategory;

    @Column(name = "issue_type")
    private String issueType;

    @Column(name = "product")
    private String product;

    @Column(name = "brand")
    private String brand;

    @Column(name = "location")
    private String location;

    @Column(name = "confidentiality")
    private String confidentiality = "INTERNAL";

    @Column(name = "priority_reason", columnDefinition = "TEXT")
    private String priorityReason;

    @Column(name = "priority_overridden")
    private boolean priorityOverridden = false;

    @Column(name = "acknowledged_date")
    private LocalDateTime acknowledgedDate;

    @Column(name = "sla_due_date")
    private LocalDateTime slaDueDate;

    @Column(name = "last_sla_warning_date")
    private LocalDateTime lastSlaWarningDate;

    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadataJson;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="backup_owner_id") @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private User backupOwner;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="master_case_id") @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private CaseRecord masterCase;

    @Column(name="parent_investigation_id") private String parentInvestigationId;
    @Column(name="case_cluster_id") private String caseClusterId;
    @Column(name="retention_until") private LocalDateTime retentionUntil;
    @Column(name="legal_hold",nullable=false) private boolean legalHold=false;

    @Column(name = "rnd_review_status")
    private String rndReviewStatus;

    @Column(name = "rnd_reviewed_date")
    private LocalDateTime rndReviewedDate;

    @Column(name = "rnd_findings", columnDefinition = "TEXT")
    private String rndFindings;

    @Column(name = "rnd_recommendation", columnDefinition = "TEXT")
    private String rndRecommendation;

    @Column(name = "action_outcome", columnDefinition = "TEXT")
    private String actionOutcome;

    @Column(name = "action_completed_date")
    private LocalDateTime actionCompletedDate;

    @Column(name = "closed_date")
    private LocalDateTime closedDate;

    @Column(nullable = false)
    private boolean archived = false;

    @Column(name = "archived_date")
    private LocalDateTime archivedDate;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdDate = now;
        updatedDate = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedDate = LocalDateTime.now();
    }
}
