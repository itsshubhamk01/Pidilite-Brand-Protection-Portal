package com.caseportal.controller;
import com.caseportal.entity.*; import com.caseportal.entity.enums.*; import com.caseportal.service.*; import lombok.RequiredArgsConstructor; import org.springframework.web.bind.annotation.*; import org.springframework.security.access.prepost.PreAuthorize; import java.time.LocalDateTime; import java.util.*;
@org.springframework.transaction.annotation.Transactional
@RestController @RequestMapping("/api/cases/{id}/governance") @RequiredArgsConstructor public class GovernanceController {
 private final CaseService cases; private final GovernanceService governance; private final CurrentUserService current; private final CaseAccessService access;
 private CaseRecord c(Long id){CaseRecord x=cases.getOrThrow(id); access.assertCanView(current.get(),x); return x;}
 @PostMapping("/requester/withdraw") public SubflowResponse withdraw(@PathVariable Long id,@RequestBody ReasonRequest r){return subflow(governance.requesterAction(c(id),current.get(),SubflowType.WITHDRAWAL,r.reason()));}
 @PostMapping("/requester/reopen") public SubflowResponse reopen(@PathVariable Long id,@RequestBody ReasonRequest r){return subflow(governance.requesterAction(c(id),current.get(),SubflowType.REOPEN,r.reason()));}
 @PostMapping("/requester/appeal") public SubflowResponse appeal(@PathVariable Long id,@RequestBody ReasonRequest r){return subflow(governance.requesterAction(c(id),current.get(),SubflowType.APPEAL,r.reason()));}
 public record ReasonRequest(String reason){}

 @GetMapping("/subflows") public List<SubflowResponse> subflows(@PathVariable Long id){List<CaseSubflow> all=governance.subflows(c(id).getId()); if(current.get().getRole()==Role.VIEWER){all=all.stream().filter(x->EnumSet.of(SubflowType.REQUESTER_CLARIFICATION,SubflowType.REQUESTER_NON_RESPONSE,SubflowType.WITHDRAWAL,SubflowType.REOPEN,SubflowType.APPEAL,SubflowType.REQUESTER_REPRESENTATION).contains(x.getType())).toList();} return all.stream().map(this::subflow).toList();}
 @PostMapping("/subflows") @PreAuthorize("hasAnyRole('SUPER_ADMIN','COPYCAT_ADMIN','COUNTERFEIT_ADMIN','RND')") public SubflowResponse start(@PathVariable Long id,@RequestBody SubflowRequest r){return subflow(governance.startSubflow(c(id),current.get(),r.type(),r.reason(),r.targetStatus(),r.deadline(),r.expectedResumeDate()));}
 @PatchMapping("/subflows/{subflowId}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','COPYCAT_ADMIN','COUNTERFEIT_ADMIN','RND')") public SubflowResponse resolve(@PathVariable Long id,@PathVariable Long subflowId,@RequestBody ResolveRequest r){return subflow(governance.resolveSubflow(c(id),current.get(),subflowId,r.state(),r.reason(),r.targetStatus()));}
 @GetMapping("/approvals") public List<ApprovalResponse> approvals(@PathVariable Long id){return governance.approvals(c(id).getId()).stream().map(this::approval).toList();}
 @PostMapping("/approvals") @PreAuthorize("hasAnyRole('SUPER_ADMIN','COPYCAT_ADMIN','COUNTERFEIT_ADMIN','RND')") public ApprovalResponse createApproval(@PathVariable Long id,@RequestBody ApprovalRequest r){return approval(governance.createApproval(c(id),current.get(),r.approverId(),r.level(),r.dueDate()));}
 @PostMapping("/approvals/{approvalId}/decision") public ApprovalResponse decision(@PathVariable Long id,@PathVariable Long approvalId,@RequestBody DecisionRequest r){return approval(governance.decideApproval(c(id),current.get(),approvalId,r.decision(),r.comments()));}
 @GetMapping("/sla") public List<SlaResponse> sla(@PathVariable Long id){return governance.slas(c(id).getId()).stream().map(x->new SlaResponse(x.getId(),x.getTimerType(),x.getStartedDate(),x.getDueDate(),x.isPaused(),x.getPauseReason(),x.isWarningSent(),x.isBreached())).toList();}
 @GetMapping("/related") public List<RelatedResponse> related(@PathVariable Long id){return governance.related(c(id).getId()).stream().filter(x->access.canView(current.get(),x.getRelatedCase())).map(x->new RelatedResponse(x.getId(),x.getRelatedCase().getId(),x.getRelatedCase().getCaseCode(),x.getRelationType())).toList();}
 @PostMapping("/related") @PreAuthorize("hasAnyRole('SUPER_ADMIN','COPYCAT_ADMIN','COUNTERFEIT_ADMIN','RND')") public RelatedResponse related(@PathVariable Long id,@RequestBody RelatedRequest r){return relatedDto(governance.linkRelated(c(id),current.get(),r.relatedCaseId(),r.relationType()));}
 private SubflowResponse subflow(CaseSubflow x){return new SubflowResponse(x.getId(),x.getType(),x.getState(),x.getReason(),x.getPreviousStatus(),x.getTargetStatus(),x.getDeadline(),x.getExpectedResumeDate(),x.getOwner()==null?null:x.getOwner().getFullName(),x.getCycleNumber(),x.getAttemptNumber(),x.getCreatedDate(),x.getUpdatedDate());}
 private ApprovalResponse approval(CaseApproval x){return new ApprovalResponse(x.getId(),x.getApprover().getId(),x.getApprover().getFullName(),x.getLevel(),x.getDecision(),x.getComments(),x.getDueDate(),x.getDecidedDate());}
 private RelatedResponse relatedDto(RelatedCase x){return new RelatedResponse(x.getId(),x.getRelatedCase().getId(),x.getRelatedCase().getCaseCode(),x.getRelationType());}
 public record SubflowRequest(SubflowType type,String reason,String targetStatus,LocalDateTime deadline,LocalDateTime expectedResumeDate){}
 public record ResolveRequest(SubflowState state,String reason,String targetStatus){}
 public record ApprovalRequest(Long approverId,int level,LocalDateTime dueDate){}
 public record DecisionRequest(ApprovalDecision decision,String comments){}
 public record RelatedRequest(Long relatedCaseId,String relationType){}
 public record SubflowResponse(Long id,SubflowType type,SubflowState state,String reason,String previousStatus,String targetStatus,LocalDateTime deadline,LocalDateTime expectedResumeDate,String ownerName,Integer cycleNumber,Integer attemptNumber,LocalDateTime createdDate,LocalDateTime updatedDate){}
 public record ApprovalResponse(Long id,Long approverId,String approverName,int level,ApprovalDecision decision,String comments,LocalDateTime dueDate,LocalDateTime decidedDate){}
 public record SlaResponse(Long id,String timerType,LocalDateTime startedDate,LocalDateTime dueDate,boolean paused,String pauseReason,boolean warningSent,boolean breached){}
 public record RelatedResponse(Long id,Long relatedCaseId,String caseCode,String relationType){}
}
