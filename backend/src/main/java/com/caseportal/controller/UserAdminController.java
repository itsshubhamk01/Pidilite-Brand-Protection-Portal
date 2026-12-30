package com.caseportal.controller;

import com.caseportal.dto.AdminDtos.*;
import com.caseportal.entity.enums.Role;
import com.caseportal.entity.enums.AccessPriority;
import com.caseportal.repository.SystemAuditLogRepository;
import com.caseportal.service.ConfigurationService;
import com.caseportal.service.UserAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@org.springframework.transaction.annotation.Transactional
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class UserAdminController {
    private final UserAdminService users;
    private final ConfigurationService config;
    private final SystemAuditLogRepository auditRepo;

    @GetMapping("/master-data/{id}/history")
    public java.util.List<java.util.Map<String,Object>> masterHistory(@PathVariable Long id){
      return auditRepo.findTop100ByEntityTypeAndEntityIdOrderByCreatedDateDesc("MASTER_DATA",id.toString()).stream()
       .map(a->java.util.Map.<String,Object>of("action",a.getAction(),"actor",a.getActor()==null?"System":a.getActor().getFullName(),"summary",a.getSummary(),"createdDate",a.getCreatedDate())).toList();
    }
    @GetMapping("/users")
    public Page<UserResponse> users(@RequestParam(required=false) String search, @RequestParam(required=false) Role role,
                                    @RequestParam(required=false) Boolean active, Pageable pageable){return users.list(search,role,active,pageable);}
    @GetMapping("/users/{id}") public UserDetailResponse user(@PathVariable Long id){return users.get(id);}
    @PostMapping("/users") public UserResponse create(@Valid @RequestBody CreateUserRequest r){return users.create(r);}
    @PutMapping("/users/{id}") public UserResponse update(@PathVariable Long id,@Valid @RequestBody UpdateUserRequest r){return users.update(id,r);}
    @PatchMapping("/users/{id}/status") public UserResponse status(@PathVariable Long id,@Valid @RequestBody StatusRequest r){return users.setStatus(id,r.active());}
    @DeleteMapping("/users/{id}") public void remove(@PathVariable Long id){users.remove(id);}
    @PostMapping("/users/{id}/reset-password") public void reset(@PathVariable Long id,@Valid @RequestBody ResetPasswordRequest r){users.resetPassword(id,r.newPassword());}


    @GetMapping("/access-matrix")
    public java.util.List<java.util.Map<String,String>> accessMatrix(){
        return java.util.List.of(
            java.util.Map.of("priority","P0_CRITICAL","role","SUPER_ADMIN","scope","All cases, users, configuration, audit and reporting","sensitive","Full control"),
            java.util.Map.of("priority","P1_OPERATIONAL","role","COPYCAT_ADMIN","scope","Copycat cases and Copycat operations","sensitive","Operational"),
            java.util.Map.of("priority","P1_OPERATIONAL","role","COUNTERFEIT_ADMIN","scope","Counterfeit cases and Counterfeit operations","sensitive","Operational"),
            java.util.Map.of("priority","P2_SPECIALIST","role","RND","scope","Assigned R&D cases, findings and R&D documents","sensitive","Restricted"),
            java.util.Map.of("priority","P3_REQUESTER","role","VIEWER","scope","Own submitted cases and permitted information","sensitive","Read/submit")
        );
    }

    @GetMapping("/settings") public java.util.List<ConfigItemResponse> settings(@RequestParam(required=false) String category){return config.settings(category);}
    @PostMapping("/settings") public ConfigItemResponse createSetting(@RequestParam String category,@RequestParam String key,@Valid @RequestBody ConfigUpdateRequest r){return config.createSetting(r,category,key);}
    @DeleteMapping("/settings/{id}") public void deleteSetting(@PathVariable Long id){config.deleteSetting(id);}
    @PutMapping("/settings/{id}") public ConfigItemResponse updateSetting(@PathVariable Long id,@Valid @RequestBody ConfigUpdateRequest r){return config.update(id,r);}
    @GetMapping("/master-data") public java.util.List<MasterDataResponse> masterData(){return config.masterData();}
    @PutMapping("/master-data/{id}") public MasterDataResponse updateMasterData(@PathVariable Long id,@Valid @RequestBody MasterDataRequest r){return config.upsertMasterData(id,r);}
    @DeleteMapping("/master-data/{id}") public void deleteMasterData(@PathVariable Long id){config.deleteMasterData(id);}
    @PostMapping("/master-data") public MasterDataResponse createMasterData(@Valid @RequestBody MasterDataRequest r){return config.upsertMasterData(null,r);}

    @GetMapping("/audit") public Page<SystemAuditResponse> audit(Pageable pageable){
        return auditRepo.findAllByOrderByCreatedDateDesc(pageable).map(a -> new SystemAuditResponse(a.getId(),a.getActor()==null?null:a.getActor().getId(),a.getActor()==null?"System":a.getActor().getFullName(),a.getAction(),a.getEntityType(),a.getEntityId(),a.getSummary(),a.getCreatedDate()));
    }
}
