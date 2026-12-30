package com.caseportal.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "case_action")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseAction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id")
    private CaseRecord caseRecord;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "performed_by_id")
    private User performedBy;

    @Column(name = "attempt_number", nullable = false)
    private int attemptNumber = 1;

    @Column(name = "action_type", nullable = false, length = 100)
    private String actionType;

    @Column(name = "action_status", nullable = false, length = 50)
    private String actionStatus;

    @Column(columnDefinition = "TEXT")
    private String outcome;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "performed_date", nullable = false)
    private LocalDateTime performedDate;

    @PrePersist
    void onCreate() {
        if (performedDate == null) performedDate = LocalDateTime.now();
    }
}
