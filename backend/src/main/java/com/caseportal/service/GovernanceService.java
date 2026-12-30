package com.caseportal.service;

import com.caseportal.entity.*; import com.caseportal.entity.enums.*; import com.caseportal.repository.*; import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.time.*; import java.util.*;
@Service @RequiredArgsConstructor public class GovernanceService {
 private final CaseSubflowRepository subflows; private final CaseApprovalRepository approvals; private final SlaTimerRepository slas; private final RelatedCaseRepository related; private final DelegationRepository delegations; private final IntegrationTransactionRepository integrations; private final UserRepository users; private final CaseRecordRepository cases; private final AuditService audit; private final CaseAccessService access; private final NotificationRepository notifications;
 private final NotificationService notificationService;
 public List<CaseSubflow> subflows(Long id){return subflows.findByCaseRecordIdOrderByCreatedDateDesc(id);} public List<CaseApproval> approvals(Long id){return approvals.findByCaseRecordIdOrderByLevelAsc(id);} public List<SlaTimer> slas(Long id){return slas.findByCaseRecordIdOrderByDueDateAsc(id);} public List<RelatedCase> related(Long id){return related.findByCaseRecordIdOrRelatedCaseId(id,id);}
 @Transactional public CaseSubflow requesterAction(CaseRecord c,User actor,SubflowType type,String reason){
  access.assertCanView(actor,c);
  if(actor.getRole()!=Role.VIEWER||!c.getRequester().getId().equals(actor.getId())) throw new IllegalArgumentException("Only the requester can use this action");
  CaseStatus target;
  if(type==SubflowType.WITHDRAWAL){
   if(c.getStatus()==CaseStatus.CLOSED||c.getStatus()==CaseStatus.REJECTED||c.getStatus()==CaseStatus.WITHDRAWN||c.getStatus()==CaseStatus.CANCELLED) throw new IllegalArgumentException("Withdrawal is not available in this state");
   target=(c.getStatus()==CaseStatus.SUBMITTED||c.getStatus()==CaseStatus.RECEIVED||c.getStatus()==CaseStatus.TRIAGED)?CaseStatus.WITHDRAWN:CaseStatus.WITHDRAWAL_REQUESTED;
  } else if(type==SubflowType.REOPEN){
   if(c.getStatus()!=CaseStatus.CLOSED&&c.getStatus()!=CaseStatus.REJECTED) throw new IllegalArgumentException("Reopen is available only for final cases"); target=CaseStatus.REOPEN_REQUEST;
  } else if(type==SubflowType.APPEAL){
   if(c.getStatus()!=CaseStatus.CLOSED&&c.getStatus()!=CaseStatus.REJECTED) throw new IllegalArgumentException("Appeal is available only for final cases"); target=CaseStatus.APPEAL;
  } else throw new IllegalArgumentException("Unsupported requester action");
  CaseSubflow x=CaseSubflow.builder().caseRecord(c).type(type).state(SubflowState.OPEN).reason(reason).previousStatus(c.getStatus().name()).targetStatus(target.name()).owner(actor).build();
  c.setStatus(target); audit.record(c,actor,AuditAction.SUBFLOW_STARTED,"status",x.getPreviousStatus(),target.name(),stageFor(c)); return subflows.save(x);
 }

 @Transactional public CaseSubflow startSubflow(CaseRecord c,User actor,SubflowType type,String reason,String targetStatus,LocalDateTime deadline,LocalDateTime resume){
  access.assertCanView(actor,c);
  if(reason==null||reason.isBlank()) throw new IllegalArgumentException("A reason is required for a controlled sub-flow");
  CaseStatus previous=c.getStatus();
  String controlledTarget = controlledTarget(type, targetStatus);
  if(controlledTarget!=null){ c.setStatus(CaseStatus.valueOf(controlledTarget)); }
  CaseSubflow x=CaseSubflow.builder().caseRecord(c).type(type).state(SubflowState.OPEN).reason(reason).previousStatus(previous.name()).targetStatus(controlledTarget).deadline(deadline).expectedResumeDate(resume).owner(actor).cycleNumber(type==SubflowType.RND_REVIEW_CYCLE?nextCycle(c):null).attemptNumber(type==SubflowType.ACTION_EXCEPTION?nextAttempt(c):null).build();
  x=subflows.save(x);
  audit.record(c,actor,AuditAction.SUBFLOW_STARTED,"status",previous.name(),c.getStatus().name(),stageFor(c));
  if(c.getCurrentOwner()!=null && !c.getCurrentOwner().getId().equals(actor.getId())) notificationsFor(c, "SUBFLOW_STARTED", "Controlled sub-flow started: "+type.name());
  return x;
 }
 private String controlledTarget(SubflowType type,String requested){
   return switch(type){
     case REQUESTER_CLARIFICATION, REQUESTER_NON_RESPONSE -> CaseStatus.PENDING_REQUESTER.name();
     case INTAKE_DEFICIENCY -> CaseStatus.INTAKE_CLARIFICATION.name();
     case REQUESTER_REPRESENTATION -> CaseStatus.PENDING_REQUESTER_REPRESENTATION.name();
     case DUPLICATE_REVIEW -> CaseStatus.DUPLICATE_REVIEW.name();
     case TRANSFER -> CaseStatus.TRANSFER_PENDING.name();
     case RND_RECLASSIFICATION -> CaseStatus.RECLASSIFICATION_RECOMMENDATION.name();
     case ON_HOLD -> CaseStatus.ON_HOLD.name();
     case APPROVAL -> CaseStatus.PENDING_APPROVAL.name();
     case ACTION_EXCEPTION -> CaseStatus.ACTION_EXCEPTION.name();
     case AMENDMENT -> CaseStatus.AMENDMENT_REQUEST.name();
     case CANCELLATION -> CaseStatus.CANCELLATION_REQUESTED.name();
     case REOPEN, APPEAL, WITHDRAWAL -> requested;
     default -> requested;
   };
 }
 private int nextAttempt(CaseRecord c){return 1;}
 private void notificationsFor(CaseRecord c,String event,String message){ if(c.getRequester()!=null) notificationService.notify(c.getRequester(),c,event,message,NotificationChannel.PORTAL); if(c.getCurrentOwner()!=null) notificationService.notify(c.getCurrentOwner(),c,event,message,NotificationChannel.PORTAL); }
 private int nextCycle(CaseRecord c){return (int)subflows.findByCaseRecordIdOrderByCreatedDateDesc(c.getId()).stream().filter(x->x.getType()==SubflowType.RND_REVIEW_CYCLE).count()+1;}
 @Transactional public void completeRequesterResponse(CaseRecord c,User actor){
   if(actor.getRole()!=Role.VIEWER || !c.getRequester().getId().equals(actor.getId())) return;
   subflows.findByCaseRecordIdOrderByCreatedDateDesc(c.getId()).stream()
     .filter(x->x.getState()==SubflowState.OPEN)
     .filter(x->EnumSet.of(SubflowType.REQUESTER_CLARIFICATION,SubflowType.REQUESTER_NON_RESPONSE,SubflowType.INTAKE_DEFICIENCY,SubflowType.REQUESTER_REPRESENTATION).contains(x.getType()))
     .findFirst().ifPresent(x->{ x.setState(SubflowState.RESOLVED); x.setUpdatedDate(LocalDateTime.now()); c.setStatus(CaseStatus.valueOf(x.getPreviousStatus())); subflows.save(x); audit.record(c,actor,AuditAction.SUBFLOW_UPDATED,"requester_response",x.getType().name(),"RESOLVED",Stage.RECEIVING); });
 }

 @Transactional public CaseSubflow resolveSubflow(CaseRecord c,User actor,Long id,SubflowState state,String reason,String targetStatus){access.assertCanView(actor,c);CaseSubflow x=subflows.findById(id).orElseThrow(()->new IllegalArgumentException("Subflow not found"));if(!x.getCaseRecord().getId().equals(c.getId()))throw new IllegalArgumentException("Subflow does not belong to case");SubflowState oldState=x.getState(); if(state==null) throw new IllegalArgumentException("Subflow state is required"); x.setState(state);if(reason!=null)x.setReason(reason);if(targetStatus!=null){try{CaseStatus next=CaseStatus.valueOf(targetStatus); if(next==CaseStatus.CLOSED||next==CaseStatus.REJECTED||next==CaseStatus.CANCELLED) throw new IllegalArgumentException("Final status requires the controlled closure workflow"); c.setStatus(next);}catch(IllegalArgumentException ex){throw new IllegalArgumentException("Invalid target status");}} else if(state==SubflowState.RESOLVED && x.getPreviousStatus()!=null){ c.setStatus(CaseStatus.valueOf(x.getPreviousStatus())); } x.setTargetStatus(targetStatus);audit.record(c,actor,AuditAction.SUBFLOW_UPDATED,"subflow",oldState.name(),state.name(),stageFor(c));return subflows.save(x);}
 @Transactional public CaseApproval createApproval(CaseRecord c,User actor,Long approverId,int level,LocalDateTime due){access.assertCanView(actor,c);User approver=users.findById(approverId).orElseThrow(()->new IllegalArgumentException("Approver not found"));CaseApproval a=CaseApproval.builder().caseRecord(c).approver(approver).level(level).decision(ApprovalDecision.PENDING).dueDate(due).build();c.setStatus(CaseStatus.PENDING_APPROVAL);audit.record(c,actor,AuditAction.STATUS_CHANGED,"status",null,CaseStatus.PENDING_APPROVAL.name(),stageFor(c));return approvals.save(a);}
 @Transactional public CaseApproval decideApproval(CaseRecord c,User actor,Long id,ApprovalDecision decision,String comments){access.assertCanView(actor,c);CaseApproval a=approvals.findById(id).orElseThrow(()->new IllegalArgumentException("Approval not found"));if(!a.getCaseRecord().getId().equals(c.getId()))throw new IllegalArgumentException("Approval does not belong to case");if(!a.getApprover().getId().equals(actor.getId())&&actor.getRole()!=Role.SUPER_ADMIN)throw new IllegalArgumentException("Only configured approver can decide");if(a.getDecision()!=ApprovalDecision.PENDING||decision==ApprovalDecision.PENDING)throw new IllegalArgumentException("Approval already settled or invalid decision");a.setDecision(decision);a.setComments(comments);a.setDecidedDate(LocalDateTime.now());if(decision==ApprovalDecision.APPROVE)c.setStatus(CaseStatus.ACTION_IN_PROGRESS);else if(decision==ApprovalDecision.RETURN_FOR_CORRECTION)c.setStatus(CaseStatus.REOPENED);else if(decision==ApprovalDecision.REJECT_REQUESTED_ACTION)c.setStatus(CaseStatus.REJECTED);audit.record(c,actor,AuditAction.APPROVAL_DECIDED,"approval",ApprovalDecision.PENDING.name(),decision.name(),stageFor(c));return approvals.save(a);}
 @Transactional public RelatedCase linkRelated(CaseRecord c,User actor,Long relatedId,String relation){access.assertCanView(actor,c);CaseRecord r=cases.findById(relatedId).orElseThrow(()->new IllegalArgumentException("Related case not found")); access.assertCanView(actor,r); if(r.getId().equals(c.getId())) throw new IllegalArgumentException("A case cannot relate to itself"); RelatedCase x=RelatedCase.builder().caseRecord(c).relatedCase(r).relationType(relation==null?"RELATED":relation).build(); x=related.save(x); audit.record(c,actor,AuditAction.RELATED_CASE_LINKED,"relatedCase",null,r.getCaseCode(),stageFor(c)); return x;}
 private Stage stageFor(CaseRecord c){return switch(c.getStatus()){case RND_ASSIGNED,RND_IN_REVIEW,RND_RETURNED,RECLASSIFICATION_RECOMMENDATION->Stage.RND;case RND_BYPASSED,ACTION_IN_PROGRESS,ACTION_EXCEPTION,CLOSED,REJECTED,CANCELLED,WITHDRAWN,PENDING_APPROVAL->Stage.ACTION;default->Stage.RECEIVING;};}
}
