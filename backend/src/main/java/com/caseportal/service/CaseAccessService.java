package com.caseportal.service;

import com.caseportal.entity.CaseRecord;
import com.caseportal.entity.User;
import com.caseportal.entity.enums.Role;
import com.caseportal.exception.AccessDeniedForCaseException;
import org.springframework.stereotype.Service;

/**
 * Central place for the RBAC visibility rules (FR-09..FR-13):
 *  - VIEWER: only their own submitted cases
 *  - RND: only cases currently assigned to them
 *  - COPYCAT_ADMIN / COUNTERFEIT_ADMIN: only cases in their own queue
 *  - SUPER_ADMIN: everything
 *
 * Keeping this in one class means the REST layer, the reporting layer,
 * and the AI chatbot's data-access layer can all call the same check
 * instead of re-implementing visibility rules three different ways.
 */
@Service
public class CaseAccessService {

    public void assertCanView(User user, CaseRecord caseRecord) {
        if (canView(user, caseRecord)) return;
        throw new AccessDeniedForCaseException("You do not have permission to view case " + caseRecord.getCaseCode());
    }

    public boolean canView(User user, CaseRecord caseRecord) {
        return switch (user.getRole()) {
            case SUPER_ADMIN -> true;
            case COPYCAT_ADMIN -> caseRecord.getCategory().name().equals("COPYCAT");
            case COUNTERFEIT_ADMIN -> caseRecord.getCategory().name().equals("COUNTERFEIT");
            case RND -> caseRecord.getCurrentOwner() != null
                    && caseRecord.getCurrentOwner().getId().equals(user.getId());
            case VIEWER -> caseRecord.getRequester().getId().equals(user.getId());
        };
    }

    public void assertIsAdminForCategory(User user, CaseRecord caseRecord) {
        boolean ok = user.getRole() == Role.SUPER_ADMIN
                || (user.getRole() == Role.COPYCAT_ADMIN && caseRecord.getCategory().name().equals("COPYCAT"))
                || (user.getRole() == Role.COUNTERFEIT_ADMIN && caseRecord.getCategory().name().equals("COUNTERFEIT"));
        if (!ok) {
            throw new AccessDeniedForCaseException("Only the owning admin can act on this case");
        }
    }

    public void assertIsAssignedRnd(User user, CaseRecord caseRecord) {
        boolean ok = user.getRole() == Role.SUPER_ADMIN
                || (user.getRole() == Role.RND && caseRecord.getCurrentOwner() != null
                    && caseRecord.getCurrentOwner().getId().equals(user.getId()));
        if (!ok) {
            throw new AccessDeniedForCaseException("Only the assigned R&D user can act on this case");
        }
    }
}
