package com.caseportal.entity;
import com.caseportal.entity.enums.ApprovalDecision;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDateTime;
@Entity @Table(name="case_approval") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CaseApproval { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id; @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="case_id",nullable=false) CaseRecord caseRecord; @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="approver_id",nullable=false) User approver; @Column(name="level",nullable=false) int level; @Enumerated(EnumType.STRING) @Column(nullable=false) ApprovalDecision decision; @Column(columnDefinition="TEXT") String comments; @Column(name="due_date") LocalDateTime dueDate; @Column(name="decided_date") LocalDateTime decidedDate; @Column(name="created_date",nullable=false) LocalDateTime createdDate; @PrePersist void create(){if(createdDate==null)createdDate=LocalDateTime.now();} }
