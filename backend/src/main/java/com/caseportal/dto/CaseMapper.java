package com.caseportal.dto;

import com.caseportal.dto.CaseDtos.*;
import com.caseportal.entity.AuditLog;
import com.caseportal.entity.CaseComment;
import com.caseportal.entity.CaseRecord;
import org.springframework.stereotype.Component;

/** Manual entity -> DTO mapping. Kept simple and explicit rather than
 *  reflection-based, so it's easy to control exactly what crosses the
 *  API boundary (e.g. never leak password hashes via a lazy User). */
@Component
public class CaseMapper {

    public CaseSummaryResponse toSummary(CaseRecord c) {
        return new CaseSummaryResponse(
                c.getId(), c.getCaseCode(), c.getCategory(), c.getStatus(), c.getPriority(),
                c.getTitle(),
                c.getRequester() != null ? c.getRequester().getFullName() : null,
                c.getCurrentOwner() != null ? c.getCurrentOwner().getFullName() : null,
                c.getCurrentQueue(), c.getCreatedDate(), c.getUpdatedDate()
        );
    }

    public CaseDetailResponse toDetail(CaseRecord c) {return toDetail(c,false);}
    public CaseDetailResponse toDetail(CaseRecord c,boolean requester) {
        return new CaseDetailResponse(
                c.getId(), c.getCaseCode(), c.getCategory(), c.getOriginalCategory(), c.getSource(),
                c.getStatus(), c.getPriority(), c.getTitle(), c.getDescription(),
                c.getRequester() != null ? c.getRequester().getFullName() : null,
                c.getRequester() != null ? c.getRequester().getEmail() : null,
                c.getRequester() != null ? c.getRequester().getEmployeeId() : null,
                c.getCurrentOwner() != null ? c.getCurrentOwner().getFullName() : null,
                c.getCurrentOwner() != null ? c.getCurrentOwner().getEmail() : null,
                c.getCurrentQueue(), c.getRejectionReason(), requester?null:c.getBypassReason(), requester?null:c.getTransferReason(),
                c.getCreatedDate(), c.getUpdatedDate(), c.getClosedDate(), c.isArchived(),
                c.getSubcategory(), c.getIssueType(), c.getProduct(), c.getBrand(), c.getLocation(), c.getConfidentiality(),
                c.getPriorityReason(), c.isPriorityOverridden(), c.getAcknowledgedDate(), c.getSlaDueDate(), requester?null:c.getMetadataJson(),
                c.getRndReviewStatus(), requester?null:c.getRndFindings(), requester?null:c.getRndRecommendation(), c.getRndReviewedDate(),
                c.getActionOutcome(), c.getActionCompletedDate()
        );
    }

    public CommentResponse toCommentResponse(CaseComment c) {
        return new CommentResponse(c.getId(), c.getAuthor().getFullName(),
                c.getStage().name(), c.getBody(), c.getCreatedDate(), c.getAuthor().getId(), c.getVisibility().name(), c.getVersionNumber(), c.isDeletedFlag());
    }

    public AuditEntryResponse toAuditResponse(AuditLog a) {
        return new AuditEntryResponse(
                a.getId(),
                a.getActor() != null ? a.getActor().getFullName() : "System",
                a.getAction().name(), a.getFieldName(), a.getOldValue(), a.getNewValue(),
                a.getStage() != null ? a.getStage().name() : null,
                a.getCreatedDate()
        );
    }
}
