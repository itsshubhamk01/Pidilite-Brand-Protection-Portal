package com.caseportal.dto;

import java.util.Map;

public class ReportDtos {

    public record DashboardSummary(
        long totalCases,
        long openCases,
        long closedCases,
        long rejectedCases,
        long rndPendingCases,
        Map<String, Long> byCategory,
        Map<String, Long> byStatus,
        double avgClosureDays,
        Map<String, Long> byMonth,
        Map<String, Long> bySource,
        Map<String, Long> byAdmin,
        Map<String, Long> byRnd
    ) {}
}
