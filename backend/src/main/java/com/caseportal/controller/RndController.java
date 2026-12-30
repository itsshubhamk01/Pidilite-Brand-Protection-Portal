package com.caseportal.controller;

import com.caseportal.dto.CaseDtos.CaseDetailResponse;
import com.caseportal.dto.CaseDtos.RndReviewRequest;
import com.caseportal.dto.CaseDtos.ReasonRequest;
import com.caseportal.dto.CaseMapper;
import com.caseportal.service.CaseService;
import com.caseportal.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@org.springframework.transaction.annotation.Transactional
@RestController
@RequestMapping("/api/cases/{id}/rnd")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN','RND')")
public class RndController {

    private final CaseService caseService;
    private final CurrentUserService currentUserService;
    private final CaseMapper mapper;

    @PostMapping("/start-review")
    public CaseDetailResponse startReview(@PathVariable Long id) {
        return mapper.toDetail(caseService.rndStartReview(id, currentUserService.get()));
    }

    @PostMapping("/return")
    public CaseDetailResponse returnToAdmin(@PathVariable Long id, @Valid @RequestBody RndReviewRequest request) {
        return mapper.toDetail(caseService.rndReturn(id, currentUserService.get(), request));
    }
}
