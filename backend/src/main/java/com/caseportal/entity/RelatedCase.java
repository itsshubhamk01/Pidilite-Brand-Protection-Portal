package com.caseportal.entity;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDateTime;
@Entity @Table(name="related_case") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RelatedCase { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id; @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="case_id",nullable=false) CaseRecord caseRecord; @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="related_case_id",nullable=false) CaseRecord relatedCase; @Column(name="relation_type",nullable=false) String relationType; @Column(name="created_date",nullable=false) LocalDateTime createdDate; @PrePersist void create(){if(createdDate==null)createdDate=LocalDateTime.now();} }
