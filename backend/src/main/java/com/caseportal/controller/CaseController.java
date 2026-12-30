package com.caseportal.controller;

import com.caseportal.dto.CaseDtos.*;
import com.caseportal.dto.CaseMapper;
import com.caseportal.entity.CaseRecord;
import com.caseportal.entity.User;
import com.caseportal.entity.enums.CaseCategory;
import com.caseportal.entity.enums.CaseSource;
import com.caseportal.entity.enums.CaseStatus;
import com.caseportal.entity.enums.Role;
import com.caseportal.entity.enums.AuditAction;
import com.caseportal.service.*;
import com.caseportal.entity.CaseDocument;
import com.caseportal.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.Resource;

import java.util.List;

@org.springframework.transaction.annotation.Transactional
@RestController
@RequestMapping("/api/cases")
@RequiredArgsConstructor
public class CaseController {

    private final CaseService caseService;
    private final com.caseportal.repository.CaseRecordRepository records;
    private final com.caseportal.repository.UserRepository users;
    private final CommentService commentService;
    private final DocumentService documentService;
    private final AuditLogQueryService auditLogQueryService;
    private final CaseAccessService caseAccessService;
    private final CurrentUserService currentUserService;
    private final CaseMapper mapper;
    private final GovernanceService governanceService;
    private final AuditService auditService;

    // ---- Intake: FR-01 (portal, requires login) ----
    @PostMapping
    public CaseSummaryResponse create(@Valid @RequestBody CreateCaseRequest request) {
        User me = currentUserService.get();
        CaseQuery.assertCanReport(me, request.category());
        CaseRecord c = caseService.createCase(request, CaseSource.PORTAL, me.getId());
        return mapper.toSummary(c);
    }

    // ---- Intake: FR-02 (other internal systems, via API) ----
    @PostMapping("/external")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COPYCAT_ADMIN','COUNTERFEIT_ADMIN')")
    public CaseSummaryResponse createExternal(@Valid @RequestBody CreateCaseRequest request,
                                               @RequestParam Long onBehalfOfUserId) {
        CaseQuery.assertCanReport(currentUserService.get(),request.category());
        CaseRecord c = caseService.createCase(request, CaseSource.API, onBehalfOfUserId);
        return mapper.toSummary(c);
    }

    // ---- Listing, scoped by role via CaseAccessService rules ----
    @GetMapping
    public Page<CaseSummaryResponse> list(@RequestParam(required = false) CaseCategory category,
                                           @RequestParam(required = false) CaseStatus status,
                                           @RequestParam(required = false) String q,
                                           @RequestParam(required=false) String group,
                                           @RequestParam(required=false) String month,
                                           Pageable pageable) {
        User me = currentUserService.get();
        if ("archived".equals(group) && me.getRole()!=Role.SUPER_ADMIN)
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN);
        Page<CaseRecord> page=records.findAll(CaseQuery.scoped(me,category,status,q,group,month),pageable);
        return page.map(mapper::toSummary);
    }

    @PostMapping("/{id}/restore")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public CaseDetailResponse restore(@PathVariable Long id) {
        CaseRecord c=caseService.getOrThrow(id);
        c.setArchived(false); c.setArchivedDate(null); records.save(c);
        auditService.record(c,currentUserService.get(),AuditAction.STATUS_CHANGED,"Restored from archive");
        return mapper.toDetail(c);
    }

    @GetMapping("/assignees")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COPYCAT_ADMIN','COUNTERFEIT_ADMIN')")
    public List<java.util.Map<String,Object>> assignees(){
      User me=currentUserService.get();
      return users.findAll().stream().filter(User::isActive).filter(u->u.getRole()==Role.RND||u.getRole()==Role.SUPER_ADMIN||u.getRole()==me.getRole()||me.getRole()==Role.SUPER_ADMIN&&u.getRole()!=Role.VIEWER)
       .map(u->java.util.Map.<String,Object>of("id",u.getId(),"fullName",u.getFullName(),"role",u.getRole().name())).toList();
    }
    @GetMapping("/{id}")
    public CaseDetailResponse get(@PathVariable Long id) {
        User me = currentUserService.get();
        CaseRecord c = caseService.getOrThrow(id);
        caseAccessService.assertCanView(me, c);
        return mapper.toDetail(c,me.getRole()==Role.VIEWER);
    }

    @PutMapping("/{id}")
    public CaseDetailResponse update(@PathVariable Long id, @Valid @RequestBody UpdateCaseRequest request) {
        User me = currentUserService.get();
        return mapper.toDetail(caseService.updateCase(id, me, request));
    }

    @PostMapping("/{id}/archive")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COPYCAT_ADMIN','COUNTERFEIT_ADMIN')")
    public CaseDetailResponse archive(@PathVariable Long id, @Valid @RequestBody ReasonRequest request) {
        return mapper.toDetail(caseService.archiveCase(id, currentUserService.get(), request.reason()));
    }

    // ---- Comments (3 stages) ----
    @PostMapping("/{id}/comments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COPYCAT_ADMIN','COUNTERFEIT_ADMIN','RND','VIEWER')")
    public CommentResponse addComment(@PathVariable Long id, @Valid @RequestBody CommentRequest request) {
        User me = currentUserService.get();
        CaseRecord c = caseService.getOrThrow(id);
        caseAccessService.assertCanView(me, c);
        if (me.getRole() == Role.VIEWER) {
            if (!c.getRequester().getId().equals(me.getId()) || !java.util.EnumSet.of(CaseStatus.PENDING_REQUESTER, CaseStatus.PENDING_REQUESTER_REPRESENTATION, CaseStatus.INTAKE_CLARIFICATION).contains(c.getStatus())) {
                throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "Requester response is not currently requested for this case");
            }
            CommentResponse response = mapper.toCommentResponse(commentService.addComment(c, me, com.caseportal.entity.enums.Stage.RECEIVING, request.body(), com.caseportal.entity.enums.Visibility.REQUESTER_VISIBLE));
            governanceService.completeRequesterResponse(c, me);
            return response;
        }
        return mapper.toCommentResponse(commentService.addComment(c, me, request.stage(), request.body(), request.visibility()));
    }

    @PutMapping("/{id}/comments/{commentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COPYCAT_ADMIN','COUNTERFEIT_ADMIN','RND')")
    public CommentResponse updateComment(@PathVariable Long id, @PathVariable Long commentId, @Valid @RequestBody UpdateCommentRequest request) {
        User me=currentUserService.get(); CaseRecord c=caseService.getOrThrow(id); caseAccessService.assertCanView(me,c);
        return mapper.toCommentResponse(commentService.updateComment(c, me, commentId, request.stage(), request.body()));
    }

    @DeleteMapping("/{id}/comments/{commentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COPYCAT_ADMIN','COUNTERFEIT_ADMIN','RND')")
    public void deleteComment(@PathVariable Long id, @PathVariable Long commentId) {
        User me=currentUserService.get(); CaseRecord c=caseService.getOrThrow(id); caseAccessService.assertCanView(me,c); commentService.deleteComment(c,me,commentId);
    }

    @GetMapping("/{id}/comments")
    public List<CommentResponse> listComments(@PathVariable Long id) {
        User me = currentUserService.get();
        CaseRecord c = caseService.getOrThrow(id);
        caseAccessService.assertCanView(me, c);
        return commentService.listForCase(id, me).stream().map(mapper::toCommentResponse).toList();
    }

    // ---- Documents at 3 stages (FR-14) ----
    @PostMapping("/{id}/documents")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COPYCAT_ADMIN','COUNTERFEIT_ADMIN','RND','VIEWER')")
    public void uploadDocument(@PathVariable Long id,
                                @RequestParam com.caseportal.entity.enums.Stage stage,
                                @RequestParam(required = false) String documentType,
                                @RequestParam("file") MultipartFile file) {
        User me = currentUserService.get();
        CaseRecord c = caseService.getOrThrow(id);
        caseAccessService.assertCanView(me, c);
        if (me.getRole() == Role.VIEWER) {
            if (!c.getRequester().getId().equals(me.getId()) || !java.util.EnumSet.of(CaseStatus.SUBMITTED, CaseStatus.RECEIVED, CaseStatus.PENDING_REQUESTER, CaseStatus.PENDING_REQUESTER_REPRESENTATION, CaseStatus.INTAKE_CLARIFICATION).contains(c.getStatus()) || stage != com.caseportal.entity.enums.Stage.RECEIVING) {
                throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "Requester evidence upload is not allowed at this stage");
            }
        }
        documentService.upload(c, me, stage, documentType, file);
    }

    @GetMapping("/{id}/documents")
    public List<DocumentResponse> documents(@PathVariable Long id) {
        User me=currentUserService.get(); CaseRecord c=caseService.getOrThrow(id); caseAccessService.assertCanView(me,c);
        return documentService.listForCase(id).stream().filter(d -> me.getRole()!=Role.VIEWER || (!d.isRemovedFlag() && !"RESTRICTED".equalsIgnoreCase(d.getConfidentiality()) && d.getStage()==com.caseportal.entity.enums.Stage.RECEIVING))
                .map(d -> new DocumentResponse(d.getId(),d.getFileName(),d.getStage().name(),d.getDocumentType(),d.getVersion(),d.getUploadedBy().getFullName(),d.getUploadDate(),d.getConfidentiality(),d.getClassification(),d.getScanStatus().name(),d.isRemovedFlag(),d.getChecksum())).toList();
    }

    @GetMapping("/{id}/documents/{documentId}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id,@PathVariable Long documentId) {
        User me=currentUserService.get(); CaseRecord c=caseService.getOrThrow(id); caseAccessService.assertCanView(me,c);
        CaseDocument d=documentService.listForCase(id).stream().filter(x->x.getId().equals(documentId)).findFirst().orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        if (me.getRole() == Role.VIEWER && (d.isRemovedFlag() || "RESTRICTED".equalsIgnoreCase(d.getConfidentiality()) || d.getStage() != com.caseportal.entity.enums.Stage.RECEIVING)) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "This document is not requester-visible");
        }
        auditService.record(c, me, AuditAction.DOCUMENT_DOWNLOADED, "document", null, d.getFileName(), d.getStage());
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + d.getFileName().replace("\"", "") + "\"")
                .body(documentService.load(d));
    }

    @DeleteMapping("/{id}/documents/{documentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COPYCAT_ADMIN','COUNTERFEIT_ADMIN','RND')")
    public void deleteDocument(@PathVariable Long id,@PathVariable Long documentId) {
        User me=currentUserService.get(); CaseRecord c=caseService.getOrThrow(id); caseAccessService.assertCanView(me,c); documentService.delete(c,me,documentId);
    }


    @GetMapping("/{id}/rnd-reviews")
    public List<RndReviewResponse> rndReviews(@PathVariable Long id) {
        User me=currentUserService.get(); CaseRecord c=caseService.getOrThrow(id); caseAccessService.assertCanView(me,c);
        return caseService.rndReviews(id).stream().map(r -> new RndReviewResponse(r.getId(), r.getCycleNumber(), r.getReviewer().getFullName(), r.getReviewStatus(),
                me.getRole()==Role.VIEWER?null:r.getFindings(), me.getRole()==Role.VIEWER?null:r.getRecommendation(), me.getRole()==Role.VIEWER?null:r.getQualityOutcome(),
                me.getRole()==Role.VIEWER?null:r.getComments(), r.getStartedDate(), r.getReturnedDate())).toList();
    }

    @GetMapping("/{id}/actions-history")
    public List<ActionResponse> actions(@PathVariable Long id) {
        User me=currentUserService.get(); CaseRecord c=caseService.getOrThrow(id); caseAccessService.assertCanView(me,c);
        return caseService.actions(id).stream().map(a -> new ActionResponse(a.getId(),a.getAttemptNumber(),a.getPerformedBy().getFullName(),a.getActionType(),a.getActionStatus(),a.getOutcome(),a.getNotes(),a.getPerformedDate())).toList();
    }

    // ---- Audit trail (FR-15) ----
    @GetMapping("/{id}/audit")
    public List<AuditEntryResponse> auditTrail(@PathVariable Long id) {
        User me = currentUserService.get();
        CaseRecord c = caseService.getOrThrow(id);
        caseAccessService.assertCanView(me, c);
        var entries = auditLogQueryService.forCase(id);
        if (me.getRole() == Role.VIEWER) {
            entries = entries.stream().filter(a -> java.util.EnumSet.of(AuditAction.CASE_CREATED, AuditAction.STATUS_CHANGED, AuditAction.REJECTED, AuditAction.CLOSED, AuditAction.TRANSFERRED_CATEGORY, AuditAction.SUBFLOW_STARTED, AuditAction.SUBFLOW_UPDATED).contains(a.getAction())).map(a -> {
                a.setOldValue(null); a.setNewValue(null); a.setFieldName(null); return a;
            }).toList();
        }
        return entries.stream().map(mapper::toAuditResponse).toList();
    }
}
