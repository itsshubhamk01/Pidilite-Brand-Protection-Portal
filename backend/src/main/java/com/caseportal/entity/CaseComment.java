package com.caseportal.entity;

import com.caseportal.entity.enums.Stage;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "case_comment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    private CaseRecord caseRecord;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Stage stage;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private com.caseportal.entity.enums.Visibility visibility = com.caseportal.entity.enums.Visibility.INTERNAL;
    @Column(name="amended_from_id") private Long amendedFromId;
    @Column(name="amendment_reason", columnDefinition="TEXT") private String amendmentReason;
    @Column(name="version_number",nullable=false) private int versionNumber=1;
    @Column(name="deleted_flag",nullable=false) private boolean deletedFlag=false;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @PrePersist
    void onCreate() {
        if (createdDate == null) createdDate = LocalDateTime.now();
    }
}
