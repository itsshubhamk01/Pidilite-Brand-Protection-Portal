package com.caseportal.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "case_rnd_review")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseRndReview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id")
    private CaseRecord caseRecord;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reviewer_id")
    private User reviewer;

    @Column(name = "cycle_number", nullable = false)
    private int cycleNumber = 1;

    @Column(name = "review_status", nullable = false, length = 40)
    private String reviewStatus = "IN_REVIEW";

    @Column(columnDefinition = "TEXT")
    private String findings;

    @Column(columnDefinition = "TEXT")
    private String recommendation;

    @Column(name = "quality_outcome", length = 120)
    private String qualityOutcome;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Column(name = "started_date", nullable = false)
    private LocalDateTime startedDate;

    @Column(name = "returned_date")
    private LocalDateTime returnedDate;

    @PrePersist
    void onCreate() {
        if (startedDate == null) startedDate = LocalDateTime.now();
    }
}
