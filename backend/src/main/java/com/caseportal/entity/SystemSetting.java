package com.caseportal.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "system_setting", uniqueConstraints = @UniqueConstraint(name="ux_system_setting_key", columnNames={"category","config_key"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SystemSetting {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 40)
    private String category;
    @Column(name="config_key", nullable = false, length = 120)
    private String configKey;
    @Column(name="config_value", nullable = false, columnDefinition="TEXT")
    private String configValue;
    @Column(nullable = false)
    private boolean secret;
    @Column(columnDefinition="TEXT")
    private String description;
    @Column(name="updated_date", nullable = false)
    private LocalDateTime updatedDate;
    @PrePersist @PreUpdate
    void touch() { updatedDate = LocalDateTime.now(); }
}
