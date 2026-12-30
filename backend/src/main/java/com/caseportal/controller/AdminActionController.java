package com.caseportal.controller;

import com.caseportal.dto.CaseDtos.*;
import com.caseportal.dto.CaseMapper;
import com.caseportal.entity.CaseRecord;
import com.caseportal.entity.User;
import com.caseportal.service.CaseService;
import com.caseportal.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Implements the 8 SRS flows (FR-05..FR-08, applied per category) plus
 * cross-category transfer. Every endpoint here is admin-only; ownership
 * of the specific case's category is re-checked inside CaseService via
 * CaseAccessService, so a Copycat admin can never act on a Counterfeit
 * case even though both share this controller.
 */
@org.springframework.transaction.annotation.Transactional
@RestController
@RequestMapping("/api/cases/{id}/actions")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN','COPYCAT_ADMIN','COUNTERFEIT_ADMIN')")
public class AdminActionController {

    private final CaseService caseService;
    private final CurrentUserService currentUserService;
    private final CaseMapper mapper;

    @PostMapping("/receive")
    public CaseDetailResponse receive(@PathVariable Long id) {
        return mapper.toDetail(caseService.receive(id, currentUserService.get()));
    }

    @PostMapping("/triage")
    public CaseDetailResponse triage(@PathVariable Long id) { return mapper.toDetail(caseService.triage(id,currentUserService.get())); }

    @PostMapping("/claim")
    public CaseDetailResponse claim(@PathVariable Long id) { return mapper.toDetail(caseService.claim(id,currentUserService.get())); }

    @PostMapping("/auto-assign")
    public CaseDetailResponse autoAssign(@PathVariable Long id) { return mapper.toDetail(caseService.autoAssign(id,currentUserService.get())); }

    @PostMapping("/assign")
    public CaseDetailResponse assign(@PathVariable Long id,@RequestParam Long ownerId) { return mapper.toDetail(caseService.assign(id,currentUserService.get(),ownerId)); }

    @PostMapping("/close")
    public CaseDetailResponse closeDirect(@PathVariable Long id) {
        return mapper.toDetail(caseService.closeDirect(id, currentUserService.get()));
    }

    @PostMapping("/reject")
    public CaseDetailResponse reject(@PathVariable Long id, @Valid @RequestBody ReasonRequest request) {
        return mapper.toDetail(caseService.reject(id, currentUserService.get(), request.reason()));
    }

    @PostMapping("/send-to-rnd")
    public CaseDetailResponse sendToRnd(@PathVariable Long id, @RequestParam Long rndUserId) {
        return mapper.toDetail(caseService.sendToRnd(id, currentUserService.get(), rndUserId));
    }

    @PostMapping("/bypass-rnd")
    public CaseDetailResponse bypassRnd(@PathVariable Long id, @Valid @RequestBody ReasonRequest request) {
        return mapper.toDetail(caseService.bypassRnd(id, currentUserService.get(), request.reason()));
    }

    @PostMapping("/final-action")
    public CaseDetailResponse finalAction(@PathVariable Long id, @RequestBody(required = false) ReasonRequest request) {
        String notes = request != null ? request.reason() : null;
        return mapper.toDetail(caseService.finalAction(id, currentUserService.get(), notes));
    }

    @PostMapping("/transfer")
    public CaseDetailResponse transfer(@PathVariable Long id, @Valid @RequestBody TransferRequest request) {
        return mapper.toDetail(caseService.transferCategory(
                id, currentUserService.get(), request.newCategory(), request.reason()));
    }
}
