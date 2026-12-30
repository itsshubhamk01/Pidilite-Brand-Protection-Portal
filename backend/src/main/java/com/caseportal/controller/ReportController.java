package com.caseportal.controller;

import com.caseportal.dto.ReportDtos.DashboardSummary;
import com.caseportal.service.ReportService;
import com.caseportal.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@org.springframework.transaction.annotation.Transactional
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN','COPYCAT_ADMIN','COUNTERFEIT_ADMIN','RND','VIEWER')")
public class ReportController {

    private final ReportService reportService;
    private final CurrentUserService currentUserService;

    @GetMapping("/dashboard")
    public DashboardSummary dashboard(@org.springframework.web.bind.annotation.RequestParam(required=false) com.caseportal.entity.enums.CaseCategory category,@org.springframework.web.bind.annotation.RequestParam(required=false) com.caseportal.entity.enums.CaseStatus status,@org.springframework.web.bind.annotation.RequestParam(required=false) String group,@org.springframework.web.bind.annotation.RequestParam(required=false) String month) {
        if("archived".equals(group)) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST);
        return reportService.buildDashboard(currentUserService.get(),category,status,group,month);
    }
}
