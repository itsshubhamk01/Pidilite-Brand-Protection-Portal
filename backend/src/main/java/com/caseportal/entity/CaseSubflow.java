package com.caseportal.entity;

import com.caseportal.entity.enums.SubflowState;
import com.caseportal.entity.enums.SubflowType;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name="case_subflow") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CaseSubflow {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="case_id",nullable=false) private CaseRecord caseRecord;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private SubflowType type;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private SubflowState state;
 @Column(columnDefinition="TEXT") private String reason;
 @Column(name="previous_status") private String previousStatus;
 @Column(name="target_status") private String targetStatus;
 @Column(name="deadline") private LocalDateTime deadline;
 @Column(name="expected_resume_date") private LocalDateTime expectedResumeDate;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="owner_id") private User owner;
 @Column(name="cycle_number") private Integer cycleNumber;
 @Column(name="attempt_number") private Integer attemptNumber;
 @Column(name="created_date",nullable=false) private LocalDateTime createdDate;
 @Column(name="updated_date",nullable=false) private LocalDateTime updatedDate;
 @PrePersist void create(){if(createdDate==null)createdDate=LocalDateTime.now(); if(updatedDate==null)updatedDate=createdDate;}
 @PreUpdate void update(){updatedDate=LocalDateTime.now();}
}
