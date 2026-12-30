package com.caseportal.entity;

import com.caseportal.entity.enums.Stage;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "case_document")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    private CaseRecord caseRecord;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by_id", nullable = false)
    private User uploadedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Stage stage;

    @Column(name = "document_type")
    private String documentType;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "storage_location", nullable = false)
    private String storageLocation;

    @Column(nullable = false)
    private int version = 1;

    @Column(name="confidentiality") private String confidentiality = "INTERNAL";
    @Column(name="classification") private String classification;
    @Column(name="checksum") private String checksum;
    @Enumerated(EnumType.STRING) @Column(name="scan_status",nullable=false) private com.caseportal.entity.enums.ScanStatus scanStatus = com.caseportal.entity.enums.ScanStatus.PENDING;
    @Column(name="removed_flag",nullable=false) private boolean removedFlag=false;

    @Column(name = "upload_date", nullable = false)
    private LocalDateTime uploadDate;

    @PrePersist
    void onCreate() {
        if (uploadDate == null) uploadDate = LocalDateTime.now();
    }
}
