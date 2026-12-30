package com.caseportal.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="master_data_item", uniqueConstraints=@UniqueConstraint(name="ux_master_group_code", columnNames={"group_name","code"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MasterDataItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="group_name", nullable=false, length=80)
    private String groupName;
    @Column(nullable=false, length=80)
    private String code;
    @Column(nullable=false, length=160)
    private String label;
    @Column(nullable=false)
    private boolean active;
    @Column(name="sort_order", nullable=false)
    private int sortOrder;
}
