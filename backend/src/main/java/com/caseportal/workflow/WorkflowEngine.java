package com.caseportal.workflow;

import com.caseportal.entity.enums.CaseStatus;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Single reusable state machine that backs all 8 flows in the SRS
 * (Direct Close / Reject / Send-to-R&D / Bypass-R&D, for each of the
 * two categories). The category never changes which transitions are
 * legal - only which admin queue owns the case - so one table of
 * transitions serves both Copycat and Counterfeit cases.
 *
 * Keeping this as data (a transition table) rather than branching
 * if/else logic is what makes it trivial to add a 9th flow later
 * without touching the service layer.
 */
@Component
public class WorkflowEngine {

    private final Map<CaseStatus, Set<WorkflowAction>> allowedActions = new EnumMap<>(CaseStatus.class);

    public WorkflowEngine() {
        allowedActions.put(CaseStatus.SUBMITTED,
                EnumSet.of(WorkflowAction.RECEIVE));

        allowedActions.put(CaseStatus.RECEIVED,
                EnumSet.of(WorkflowAction.TRIAGE, WorkflowAction.REJECT, WorkflowAction.CLOSE_DIRECT,
                           WorkflowAction.SEND_TO_RND, WorkflowAction.BYPASS_RND,
                           WorkflowAction.TRANSFER_CATEGORY));

        allowedActions.put(CaseStatus.TRIAGED, EnumSet.of(WorkflowAction.ASSIGN, WorkflowAction.REJECT, WorkflowAction.CLOSE_DIRECT, WorkflowAction.SEND_TO_RND, WorkflowAction.BYPASS_RND, WorkflowAction.TRANSFER_CATEGORY));
        allowedActions.put(CaseStatus.ASSIGNED, EnumSet.of(WorkflowAction.REJECT, WorkflowAction.CLOSE_DIRECT, WorkflowAction.SEND_TO_RND, WorkflowAction.BYPASS_RND, WorkflowAction.TRANSFER_CATEGORY));
        allowedActions.put(CaseStatus.RND_ASSIGNED,
                EnumSet.of(WorkflowAction.RND_REVIEW, WorkflowAction.TRANSFER_CATEGORY));

        allowedActions.put(CaseStatus.RND_IN_REVIEW,
                EnumSet.of(WorkflowAction.RND_RETURN));

        allowedActions.put(CaseStatus.RND_RETURNED,
                EnumSet.of(WorkflowAction.FINAL_ACTION, WorkflowAction.REJECT,
                           WorkflowAction.TRANSFER_CATEGORY));

        allowedActions.put(CaseStatus.RND_BYPASSED, EnumSet.of(WorkflowAction.FINAL_ACTION));

        allowedActions.put(CaseStatus.ACTION_IN_PROGRESS,
                EnumSet.of(WorkflowAction.FINAL_ACTION));

        // Terminal states - no further actions.
        allowedActions.put(CaseStatus.CLOSED, EnumSet.noneOf(WorkflowAction.class));
        allowedActions.put(CaseStatus.REJECTED, EnumSet.noneOf(WorkflowAction.class));
    }

    public void assertAllowed(CaseStatus current, WorkflowAction action) {
        Set<WorkflowAction> allowed = allowedActions.getOrDefault(current, Set.of());
        if (!allowed.contains(action)) {
            throw new WorkflowException(
                "Action " + action + " is not allowed from status " + current);
        }
    }

    public CaseStatus nextStatus(WorkflowAction action) {
        return switch (action) {
            case RECEIVE -> CaseStatus.RECEIVED;
            case TRIAGE -> CaseStatus.TRIAGED;
            case ASSIGN -> CaseStatus.ASSIGNED;
            case REJECT -> CaseStatus.REJECTED;
            case CLOSE_DIRECT -> CaseStatus.CLOSED;
            case SEND_TO_RND -> CaseStatus.RND_ASSIGNED;
            case RND_REVIEW -> CaseStatus.RND_IN_REVIEW;
            case RND_RETURN -> CaseStatus.RND_RETURNED;
            case BYPASS_RND -> CaseStatus.RND_BYPASSED;
            case FINAL_ACTION -> CaseStatus.CLOSED;
            case TRANSFER_CATEGORY -> null; // status unchanged, only category/queue change
        };
    }

    public boolean requiresReason(WorkflowAction action) {
        return switch (action) {
            case REJECT, BYPASS_RND, TRANSFER_CATEGORY -> true;
            default -> false;
        };
    }
}
