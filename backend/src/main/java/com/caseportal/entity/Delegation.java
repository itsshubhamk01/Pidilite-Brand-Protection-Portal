package com.caseportal.entity;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDateTime;
@Entity @Table(name="delegation") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Delegation { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id; @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="from_user_id",nullable=false) User fromUser; @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="to_user_id",nullable=false) User toUser; @Column(name="category") String category; @Column(name="start_date",nullable=false) LocalDateTime startDate; @Column(name="end_date",nullable=false) LocalDateTime endDate; @Column(name="reason",columnDefinition="TEXT") String reason; @Column(name="active") boolean active=true; }
