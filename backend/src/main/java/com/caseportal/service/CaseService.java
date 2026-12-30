package com.caseportal.service;

import com.caseportal.dto.CaseDtos.*;
import com.caseportal.entity.CaseRecord;
import com.caseportal.entity.User;
import com.caseportal.entity.enums.*;
import com.caseportal.exception.ResourceNotFoundException;
import com.caseportal.repository.CaseRecordRepository;
import com.caseportal.repository.UserRepository;
import com.caseportal.repository.SystemSettingRepository;
import com.caseportal.repository.CaseDocumentRepository;
import com.caseportal.repository.CaseSubflowRepository;
import com.caseportal.repository.CaseApprovalRepository;
import com.caseportal.repository.CaseRndReviewRepository;
import com.caseportal.repository.CaseActionRepository;
import com.caseportal.workflow.WorkflowAction;
import com.caseportal.workflow.WorkflowEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.EnumSet;

/**
 * Orchestrates the full case lifecycle described in the SRS:
 * intake (FR-01/FR-02) -> classification & routing (FR-03/FR-04) ->
 * one of the 8 admin actions (FR-05..FR-08) -> audit trail (FR-15).
 *
 * All state transitions are delegated to WorkflowEngine so the 8 flows
 * stay data-driven instead of branching logic scattered across methods.
 */
@Service
@RequiredArgsConstructor
public class CaseService {

    private final CaseRecordRepository caseRecordRepository;
    @org.springframework.beans.factory.annotation.Value("${app.recruiter-access:false}") private boolean recruiterAccess;
    private final UserRepository userRepository;
    private final WorkflowEngine workflowEngine;
    private final AuditService auditService;
    private final CaseAccessService caseAccessService;
    private final NotificationService notificationService;
    private final SlaService slaService;
    private final SystemSettingRepository systemSettingRepository;
    private final CaseDocumentRepository caseDocumentRepository;
    private final CaseSubflowRepository caseSubflowRepository;
    private final CaseApprovalRepository caseApprovalRepository;
    private final CaseRndReviewRepository caseRndReviewRepository;
    private final CaseActionRepository caseActionRepository;
    private final IntegrationService integrationService;
    private final com.caseportal.repository.DelegationRepository delegations;

    // Simple in-memory case-number sequence per year, for the demo. In a
    // real deployment this becomes a DB sequence per year.

    // ---------- Intake (FR-01, FR-02) ----------

    @Transactional
    public CaseRecord createCase(CreateCaseRequest request, CaseSource source, Long requesterId) {
        if (recruiterAccess && caseRecordRepository.count() >= 125) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.TOO_MANY_REQUESTS,"Shared showcase case limit reached");
        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Requester not found"));

        CaseQuery.assertCanReport(requester,request.category());
        if (source == CaseSource.API && request.apiCorrelationId() != null && !request.apiCorrelationId().isBlank()) {
            var existing = caseRecordRepository.findByApiCorrelationId(request.apiCorrelationId());
            if (existing.isPresent()) {
                if(!existing.get().getRequester().getId().equals(requesterId) || existing.get().getCategory()!=request.category()) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,"Correlation ID already used");
                return existing.get();
            }
        }

        String queue = request.category() == CaseCategory.COPYCAT ? "COPYCAT_ADMIN" : "COUNTERFEIT_ADMIN";

        CaseRecord caseRecord = CaseRecord.builder()
                .caseCode(generateCaseCode(request.category()))
                .category(request.category())
                .originalCategory(request.category())
                .source(source)
                .externalReferenceId(request.externalReferenceId())
                .apiCorrelationId(request.apiCorrelationId())
                .requester(requester)
                .title(request.title())
                .description(request.description())
                .priority(request.priority() == null ? Priority.MEDIUM : request.priority())
                .subcategory(request.subcategory()).issueType(request.issueType()).product(request.product()).brand(request.brand())
                .location(request.location()).confidentiality(request.confidentiality()==null?"INTERNAL":request.confidentiality())
                .metadataJson(request.metadataJson()).status(CaseStatus.SUBMITTED)
                .currentQueue(queue)
                .build();

        caseRecord = caseRecordRepository.save(caseRecord);
        auditService.record(caseRecord, requester, AuditAction.CASE_CREATED,
                "Case submitted via " + source);
        slaService.initialize(caseRecord);
        notificationService.caseEvent(caseRecord,"CASE_SUBMITTED","Case " + caseRecord.getCaseCode() + " was submitted and routed to " + queue);
        integrationService.record(source==CaseSource.API?"EMPLOYEE_APPLICATION_API":"PORTAL","CASE_CREATED",caseRecord.getCaseCode());
        return caseRecord;
    }

    private String generateCaseCode(CaseCategory category) {
        String prefix = category == CaseCategory.COPYCAT ? "CC" : "CF";
        return prefix + "-" + Year.now().getValue() + "-" + String.format("%06d", caseRecordRepository.nextCaseNumber());
    }

    private User activeDelegate(User user,CaseCategory category){
      var now=LocalDateTime.now();
      return delegations.findByActiveTrueOrderByEndDateAsc().stream()
        .filter(d->d.getFromUser().getId().equals(user.getId())&&!now.isBefore(d.getStartDate())&&now.isBefore(d.getEndDate()))
        .filter(d->d.getCategory()==null||d.getCategory().isBlank()||d.getCategory().equals(category.name()))
        .map(com.caseportal.entity.Delegation::getToUser).filter(u->u.isActive()&&u.getRole()==user.getRole()).findFirst().orElse(user);
    }
    // ---------- Admin acknowledges intake ----------

    @Transactional
    public CaseRecord receive(Long caseId, User actor) {
        CaseRecord caseRecord = getOrThrow(caseId);
        caseAccessService.assertIsAdminForCategory(actor, caseRecord);
        transition(caseRecord, WorkflowAction.RECEIVE, actor, null, Stage.RECEIVING);
        caseRecord.setAcknowledgedDate(LocalDateTime.now());
        return caseRecord;
    }

    @Transactional
    public CaseRecord triage(Long caseId, User actor) {
        CaseRecord c=getOrThrow(caseId); caseAccessService.assertIsAdminForCategory(actor,c); transition(c,WorkflowAction.TRIAGE,actor,null,Stage.RECEIVING); return c;
    }

    @Transactional
    public CaseRecord claim(Long caseId, User actor) {
        CaseRecord c=getOrThrow(caseId); caseAccessService.assertIsAdminForCategory(actor,c); c.setCurrentOwner(actor); if(c.getStatus()==CaseStatus.RECEIVED||c.getStatus()==CaseStatus.TRIAGED) transition(c,WorkflowAction.ASSIGN,actor,"Claimed by "+actor.getFullName(),Stage.RECEIVING); return c;
    }

    @Transactional
    public CaseRecord autoAssign(Long caseId, User actor) {
        CaseRecord c=getOrThrow(caseId); caseAccessService.assertIsAdminForCategory(actor,c); Role target=c.getCategory()==CaseCategory.COPYCAT?Role.COPYCAT_ADMIN:Role.COUNTERFEIT_ADMIN; User owner=userRepository.findFirstByRoleAndActiveTrueOrderByIdAsc(target).orElse(actor); owner=activeDelegate(owner,c.getCategory()); c.setCurrentOwner(owner); if(c.getStatus()==CaseStatus.RECEIVED||c.getStatus()==CaseStatus.TRIAGED) transition(c,WorkflowAction.ASSIGN,actor,"Rule-based allocation to "+owner.getFullName(),Stage.RECEIVING); return c;
    }

    @Transactional
    public CaseRecord assign(Long caseId, User actor, Long ownerId) {
        CaseRecord c=getOrThrow(caseId); caseAccessService.assertIsAdminForCategory(actor,c);
        User owner=userRepository.findById(ownerId).orElseThrow(()->new ResourceNotFoundException("Owner not found"));
        if(owner.getRole()!=Role.COPYCAT_ADMIN && owner.getRole()!=Role.COUNTERFEIT_ADMIN && owner.getRole()!=Role.SUPER_ADMIN) throw new IllegalArgumentException("Owner must be an Admin");
        if((c.getCategory()==CaseCategory.COPYCAT && owner.getRole()==Role.COUNTERFEIT_ADMIN)||(c.getCategory()==CaseCategory.COUNTERFEIT && owner.getRole()==Role.COPYCAT_ADMIN)) throw new IllegalArgumentException("Owner must belong to the case category");
        if(!owner.isActive())throw new IllegalArgumentException("Owner is inactive"); owner=activeDelegate(owner,c.getCategory()); c.setCurrentOwner(owner); transition(c,WorkflowAction.ASSIGN,actor,"Assigned to "+owner.getFullName(),Stage.RECEIVING); return c;
    }

    // ---------- Flow 1: Direct Close ----------

    @Transactional
    public CaseRecord closeDirect(Long caseId, User actor) {
        CaseRecord caseRecord = getOrThrow(caseId);
        caseAccessService.assertIsAdminForCategory(actor, caseRecord);
        validateClosure(caseRecord);
        caseActionRepository.save(com.caseportal.entity.CaseAction.builder()
                .caseRecord(caseRecord).performedBy(actor).attemptNumber((int) caseActionRepository.countByCaseRecordId(caseId)+1)
                .actionType("DIRECT_CLOSE").actionStatus("COMPLETED").outcome("Case closed directly after review").notes("No R&D or action process required").build());
        caseRecord.setActionOutcome("Case closed directly after review");
        caseRecord.setActionCompletedDate(LocalDateTime.now());
        transition(caseRecord, WorkflowAction.CLOSE_DIRECT, actor, null, Stage.ACTION);
        caseRecord.setClosedDate(LocalDateTime.now());
        return caseRecord;
    }

    // ---------- Flow 2: Reject (mandatory reason) ----------

    @Transactional
    public CaseRecord reject(Long caseId, User actor, String reason) {
        requireReason(reason);
        CaseRecord caseRecord = getOrThrow(caseId);
        caseAccessService.assertIsAdminForCategory(actor, caseRecord);
        caseRecord.setRejectionReason(reason);
        transition(caseRecord, WorkflowAction.REJECT, actor, reason, Stage.ACTION);
        return caseRecord;
    }

    // ---------- Flow 3: Send to R&D ----------

    @Transactional
    public CaseRecord sendToRnd(Long caseId, User actor, Long rndUserId) {
        CaseRecord caseRecord = getOrThrow(caseId);
        caseAccessService.assertIsAdminForCategory(actor, caseRecord);

        User rndUser = userRepository.findById(rndUserId)
                .orElseThrow(() -> new ResourceNotFoundException("R&D user not found"));
        caseRecord.setBackupOwner(caseRecord.getCurrentOwner());
        if (rndUser.getRole() != Role.RND) {
            throw new IllegalArgumentException("Target user is not an R&D role");
        }

        if(!rndUser.isActive())throw new IllegalArgumentException("R&D user is inactive"); rndUser=activeDelegate(rndUser,caseRecord.getCategory());
        caseRecord.setCurrentOwner(rndUser);
        caseRecord.setCurrentQueue("RND");
        caseRecord.setRndReviewStatus("ASSIGNED");
        transition(caseRecord, WorkflowAction.SEND_TO_RND, actor,
                "Assigned to " + rndUser.getFullName(), Stage.RND);
        if (caseRecord.getBackupOwner() != null) {
            notificationService.notify(caseRecord.getBackupOwner(), caseRecord, "RND_ASSIGNED",
                    "R&D assignment: " + caseRecord.getCaseCode() + " is now with " + rndUser.getFullName(), NotificationChannel.PORTAL);
        }
        return caseRecord;
    }

    @Transactional
    public CaseRecord rndStartReview(Long caseId, User actor) {
        CaseRecord caseRecord = getOrThrow(caseId);
        caseAccessService.assertIsAssignedRnd(actor, caseRecord);
        transition(caseRecord, WorkflowAction.RND_REVIEW, actor, null, Stage.RND);
        int cycle = caseRndReviewRepository.findByCaseRecordIdOrderByCycleNumberDesc(caseId).stream().mapToInt(com.caseportal.entity.CaseRndReview::getCycleNumber).max().orElse(0) + 1;
        caseRecord.setRndReviewStatus("IN_REVIEW");
        caseRndReviewRepository.save(com.caseportal.entity.CaseRndReview.builder().caseRecord(caseRecord).reviewer(actor).cycleNumber(cycle).reviewStatus("IN_REVIEW").build());
        return caseRecord;
    }

    @Transactional
    public CaseRecord rndReturn(Long caseId, User actor, RndReviewRequest request) {
        CaseRecord caseRecord = getOrThrow(caseId);
        caseAccessService.assertIsAssignedRnd(actor, caseRecord);
        String originalQueue = caseRecord.getCategory() == CaseCategory.COPYCAT ? "COPYCAT_ADMIN" : "COUNTERFEIT_ADMIN";
        var activeReview = caseRndReviewRepository.findFirstByCaseRecordIdAndReviewStatusOrderByCycleNumberDesc(caseId, "IN_REVIEW")
                .orElseGet(() -> caseRndReviewRepository.save(com.caseportal.entity.CaseRndReview.builder().caseRecord(caseRecord).reviewer(actor).cycleNumber(1).reviewStatus("IN_REVIEW").build()));
        activeReview.setReviewStatus("RETURNED");
        activeReview.setFindings(request.findings());
        activeReview.setRecommendation(request.recommendation());
        activeReview.setQualityOutcome(request.qualityOutcome());
        activeReview.setComments(request.comments());
        activeReview.setReturnedDate(LocalDateTime.now());
        caseRndReviewRepository.save(activeReview);
        caseRecord.setRndReviewStatus("RETURNED");
        caseRecord.setRndReviewedDate(LocalDateTime.now());
        caseRecord.setRndFindings(request.findings());
        caseRecord.setRndRecommendation(request.recommendation());
        caseRecord.setCurrentQueue(originalQueue);
        if(caseRecord.getBackupOwner()!=null){
            User adminOwner = caseRecord.getBackupOwner();
            caseRecord.setCurrentOwner(adminOwner);
            caseRecord.setBackupOwner(null);
            notificationService.notify(adminOwner, caseRecord, "RND_RETURNED",
                    "R&D review returned for " + caseRecord.getCaseCode(), NotificationChannel.PORTAL);
        }
        transition(caseRecord, WorkflowAction.RND_RETURN, actor, request.recommendation(), Stage.RND);
        return caseRecord;
    }

    // ---------- Flow 4: Bypass R&D (mandatory reason) ----------

    @Transactional
    public CaseRecord bypassRnd(Long caseId, User actor, String reason) {
        requireReason(reason);
        CaseRecord caseRecord = getOrThrow(caseId);
        caseAccessService.assertIsAdminForCategory(actor, caseRecord);
        caseRecord.setBypassReason(reason);
        transition(caseRecord, WorkflowAction.BYPASS_RND, actor, reason, Stage.ACTION);
        return caseRecord;
    }

    // Final action taken by admin after R&D returns findings, or after bypass.
    @Transactional
    public CaseRecord finalAction(Long caseId, User actor, String notes) {
        CaseRecord caseRecord = getOrThrow(caseId);
        caseAccessService.assertIsAdminForCategory(actor, caseRecord);
        if(notes==null||notes.isBlank()) throw new IllegalArgumentException("Action outcome notes are required");
        validateClosure(caseRecord);
        com.caseportal.entity.CaseAction action = com.caseportal.entity.CaseAction.builder()
                .caseRecord(caseRecord).performedBy(actor).attemptNumber((int) caseActionRepository.countByCaseRecordId(caseId)+1)
                .actionType("FINAL_CASE_ACTION").actionStatus("COMPLETED").outcome(notes).notes(notes).build();
        caseActionRepository.save(action);
        caseRecord.setActionOutcome(notes);
        caseRecord.setActionCompletedDate(LocalDateTime.now());
        transition(caseRecord, WorkflowAction.FINAL_ACTION, actor, notes, Stage.ACTION);
        caseRecord.setClosedDate(LocalDateTime.now());
        return caseRecord;
    }

    // ---------- Cross-category transfer (any admin-owned, active state) ----------

    @Transactional
    public CaseRecord transferCategory(Long caseId, User actor, CaseCategory newCategory, String reason) {
        requireReason(reason);
        CaseRecord caseRecord = getOrThrow(caseId);
        caseAccessService.assertIsAdminForCategory(actor, caseRecord);
        workflowEngine.assertAllowed(caseRecord.getStatus(), WorkflowAction.TRANSFER_CATEGORY);

        CaseCategory oldCategory = caseRecord.getCategory();
        String newQueue = newCategory == CaseCategory.COPYCAT ? "COPYCAT_ADMIN" : "COUNTERFEIT_ADMIN";

        caseRecord.setCategory(newCategory);
        caseRecord.setCurrentQueue(newQueue);
        caseRecord.setTransferReason(reason);

        auditService.record(caseRecord, actor, AuditAction.TRANSFERRED_CATEGORY,
                "category", oldCategory.name(), newCategory.name(), null);
        return caseRecord;
    }


    @Transactional
    public CaseRecord updateCase(Long caseId, User actor, UpdateCaseRequest request) {
        CaseRecord c = getOrThrow(caseId);
        caseAccessService.assertCanView(actor, c);
        boolean categoryAdmin = actor.getRole() == Role.SUPER_ADMIN
                || (actor.getRole() == Role.COPYCAT_ADMIN && c.getCategory() == CaseCategory.COPYCAT)
                || (actor.getRole() == Role.COUNTERFEIT_ADMIN && c.getCategory() == CaseCategory.COUNTERFEIT);
        boolean requesterEdit = actor.getRole() == Role.VIEWER
                && c.getRequester() != null && c.getRequester().getId().equals(actor.getId())
                && (c.getStatus() == CaseStatus.SUBMITTED || c.getStatus() == CaseStatus.RECEIVED);
        if (!categoryAdmin && !requesterEdit) {
            throw new IllegalArgumentException("This case is not editable for your role or current status");
        }
        if (c.isArchived() || EnumSet.of(CaseStatus.CLOSED, CaseStatus.REJECTED, CaseStatus.WITHDRAWN, CaseStatus.CANCELLED).contains(c.getStatus())) {
            throw new IllegalArgumentException("Final or archived cases must use the governed amendment/reopen process");
        }
        String oldTitle = c.getTitle();
        Priority oldPriority = c.getPriority();
        c.setTitle(request.title()); c.setDescription(request.description()); c.setPriority(request.priority());
        c.setSubcategory(request.subcategory()); c.setIssueType(request.issueType()); c.setProduct(request.product()); c.setBrand(request.brand());
        c.setLocation(request.location()); c.setConfidentiality(request.confidentiality()==null?c.getConfidentiality():request.confidentiality()); c.setMetadataJson(request.metadataJson());
        caseRecordRepository.save(c);
        auditService.record(c, actor, AuditAction.CASE_UPDATED, "title", oldTitle, c.getTitle(), Stage.RECEIVING);
        auditService.record(c, actor, AuditAction.CASE_UPDATED, "priority", oldPriority.name(), c.getPriority().name(), Stage.RECEIVING);
        return c;
    }

    @Transactional
    public CaseRecord archiveCase(Long caseId, User actor, String reason) {
        requireReason(reason);
        CaseRecord c = getOrThrow(caseId);
        caseAccessService.assertIsAdminForCategory(actor, c);
        if (c.isLegalHold()) throw new IllegalArgumentException("Case is on legal hold");
        if (c.isArchived()) return c;
        c.setArchived(true); c.setArchivedDate(LocalDateTime.now());
        caseRecordRepository.save(c);
        auditService.record(c, actor, AuditAction.CASE_ARCHIVED, "archive", "false", reason, Stage.ACTION);
        return c;
    }

    public java.util.List<com.caseportal.entity.CaseRndReview> rndReviews(Long caseId) {
        return caseRndReviewRepository.findByCaseRecordIdOrderByCycleNumberDesc(caseId);
    }

    public java.util.List<com.caseportal.entity.CaseAction> actions(Long caseId) {
        return caseActionRepository.findByCaseRecordIdOrderByPerformedDateDesc(caseId);
    }

    // ---------- Shared transition helper ----------

    private void transition(CaseRecord caseRecord, WorkflowAction action, User actor, String detail, Stage stage) {
        workflowEngine.assertAllowed(caseRecord.getStatus(), action);
        CaseStatus oldStatus = caseRecord.getStatus();
        CaseStatus newStatus = workflowEngine.nextStatus(action);
        if (newStatus != null) {
            caseRecord.setStatus(newStatus);
        }
        auditService.record(caseRecord, actor, mapToAuditAction(action),
                "status", oldStatus.name(), newStatus == null ? oldStatus.name() : newStatus.name(), stage);
        notificationService.caseEvent(caseRecord, "STATUS_" + (newStatus == null ? oldStatus : newStatus),
                "Case " + caseRecord.getCaseCode() + " moved from " + oldStatus + " to " + (newStatus == null ? oldStatus : newStatus));
        integrationService.record("EVENT_WEBHOOK","CASE_STATUS_CHANGED",caseRecord.getCaseCode()+"|"+(newStatus==null?oldStatus:newStatus));
    }

    private AuditAction mapToAuditAction(WorkflowAction action) {
        return switch (action) {
            case RECEIVE, TRIAGE, ASSIGN, RND_REVIEW -> AuditAction.STATUS_CHANGED;
            case REJECT -> AuditAction.REJECTED;
            case CLOSE_DIRECT, FINAL_ACTION -> AuditAction.CLOSED;
            case SEND_TO_RND -> AuditAction.RND_ASSIGNED;
            case RND_RETURN -> AuditAction.RND_RETURNED;
            case BYPASS_RND -> AuditAction.RND_BYPASSED;
            case TRANSFER_CATEGORY -> AuditAction.TRANSFERRED_CATEGORY;
        };
    }

    private void validateClosure(CaseRecord c) {
        if (c.getTitle()==null||c.getTitle().isBlank()) throw new IllegalArgumentException("Closure requires a case title");
        boolean evidenceRequired=systemSettingRepository.findByCategoryAndConfigKey("WORKFLOW","closure.evidence.required").map(x->Boolean.parseBoolean(x.getConfigValue())).orElse(false);
        if(evidenceRequired && caseDocumentRepository.findByCaseRecordIdOrderByUploadDateDesc(c.getId()).stream().noneMatch(d->!d.isRemovedFlag())) throw new IllegalArgumentException("Closure requires evidence");
        if(caseSubflowRepository.countByCaseRecordIdAndState(c.getId(),SubflowState.OPEN)>0) throw new IllegalArgumentException("Resolve all open sub-flows before closure");
        boolean approvalRequired=(c.getPriority()==Priority.CRITICAL && systemSettingRepository.findByCategoryAndConfigKey("WORKFLOW","approval.critical.priority.required").map(x->Boolean.parseBoolean(x.getConfigValue())).orElse(false)) || (c.getPriority()==Priority.HIGH && systemSettingRepository.findByCategoryAndConfigKey("WORKFLOW","approval.high.priority.required").map(x->Boolean.parseBoolean(x.getConfigValue())).orElse(false));
        if(approvalRequired && caseApprovalRepository.countByCaseRecordIdAndDecision(c.getId(),ApprovalDecision.APPROVE)==0) throw new IllegalArgumentException("Risk-based approval is required before closure for this priority");
    }

    private void requireReason(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A reason is required for this action");
        }
    }

    // ---------- Queries ----------

    public CaseRecord getOrThrow(Long caseId) {
        return caseRecordRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("Case not found: " + caseId));
    }

    public CaseRecord getByCode(String caseCode) {
        return caseRecordRepository.findByCaseCode(caseCode)
                .orElseThrow(() -> new ResourceNotFoundException("Case not found: " + caseCode));
    }

    public Page<CaseRecord> search(CaseCategory category, CaseStatus status, String queue, Pageable pageable) {
        return caseRecordRepository.search(category, status, queue, pageable);
    }

    public Page<CaseRecord> searchAdvanced(String q, CaseCategory category, CaseStatus status, String queue, Pageable pageable) {
        return caseRecordRepository.advancedSearch(q==null||q.isBlank()?null:q.trim(), category, status, queue, pageable);
    }

    public Page<CaseRecord> searchByCategory(
            CaseCategory category,
            CaseStatus status,
            Pageable pageable) {
        return caseRecordRepository.searchByCategory(category, status, pageable);
    }

    public Page<CaseRecord> searchAdvancedByCategory(
            String q,
            CaseCategory category,
            CaseStatus status,
            Pageable pageable) {
        String query = (q == null || q.isBlank()) ? null : q.trim();
        return caseRecordRepository.advancedSearchByCategory(
                query, category, status, pageable);
    }
    public Page<CaseRecord> findByRequester(Long requesterId, Pageable pageable) {
        return caseRecordRepository.findByRequesterId(requesterId, pageable);
    }

    public Page<CaseRecord> findByOwner(Long ownerId, Pageable pageable) {
        return caseRecordRepository.findByCurrentOwnerId(ownerId, pageable);
    }
}
