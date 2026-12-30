package com.caseportal.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import com.caseportal.entity.enums.NotificationChannel;

@Entity
@Table(name = "notification")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "case_id")
    private CaseRecord caseRecord;

    @Column(nullable = false) private String eventType;
    @Column(nullable = false, columnDefinition = "TEXT") private String message;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private NotificationChannel channel = NotificationChannel.PORTAL;
    @Column(name="delivery_status",nullable=false) private String deliveryStatus="DELIVERED";
    @Column(name="retry_count",nullable=false) private int retryCount=0;
    @Column(name="correlation_id") private String correlationId;
    @Column(nullable = false) private boolean readFlag = false;
    @Column(nullable = false) private LocalDateTime createdDate;

    @PrePersist void onCreate() { if (createdDate == null) createdDate = LocalDateTime.now(); }
}
