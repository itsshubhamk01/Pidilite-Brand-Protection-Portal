package com.caseportal.service;

import com.caseportal.dto.AdminDtos.*;
import com.caseportal.entity.MasterDataItem;
import com.caseportal.entity.SystemSetting;
import com.caseportal.entity.User;
import com.caseportal.repository.MasterDataRepository;
import com.caseportal.repository.SystemSettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service @RequiredArgsConstructor
public class ConfigurationService {
    private final SystemSettingRepository settingRepo;
    private final MasterDataRepository masterRepo;
    private final CurrentUserService currentUserService;
    private final SystemAuditService audit;

    public List<ConfigItemResponse> settings(String category){
        List<SystemSetting> list = category == null || category.isBlank() ? settingRepo.findAllByOrderByCategoryAscConfigKeyAsc() : settingRepo.findByCategoryOrderByConfigKeyAsc(category);
        return list.stream().map(s -> new ConfigItemResponse(s.getId(),s.getCategory(),s.getConfigKey(),s.isSecret()?"••••••":s.getConfigValue(),s.isSecret(),s.getDescription(),s.getUpdatedDate())).toList();
    }
    @Transactional public ConfigItemResponse update(Long id, ConfigUpdateRequest r){
        User actor=currentUserService.get(); SystemSetting s=settingRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Configuration not found"));
        s.setConfigValue(r.configValue()); if(r.secret()!=null)s.setSecret(r.secret()); s.setDescription(r.description()); settingRepo.save(s);
        audit.record(actor,"CONFIG_UPDATED","SETTING",id.toString(),"Updated "+s.getCategory()+" / "+s.getConfigKey());
        return new ConfigItemResponse(s.getId(),s.getCategory(),s.getConfigKey(),s.isSecret()?"••••••":s.getConfigValue(),s.isSecret(),s.getDescription(),s.getUpdatedDate());
    }
    @Transactional public ConfigItemResponse createSetting(ConfigUpdateRequest r, String category, String key){
        User actor=currentUserService.get();
        if(settingRepo.findByCategoryOrderByConfigKeyAsc(category).stream().anyMatch(x -> x.getConfigKey().equalsIgnoreCase(key))) throw new IllegalArgumentException("Configuration key already exists");
        SystemSetting s=SystemSetting.builder().category(category.toUpperCase()).configKey(key).configValue(r.configValue()).secret(r.secret()!=null && r.secret()).description(r.description()).build();
        settingRepo.save(s); audit.record(actor,"SETTING_CREATED","SETTING",s.getId().toString(),"Created "+s.getCategory()+" / "+s.getConfigKey());
        return new ConfigItemResponse(s.getId(),s.getCategory(),s.getConfigKey(),s.isSecret()?"••••••":s.getConfigValue(),s.isSecret(),s.getDescription(),s.getUpdatedDate());
    }
    @Transactional public void deleteSetting(Long id){
        User actor=currentUserService.get(); SystemSetting s=settingRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Configuration not found"));
        settingRepo.delete(s); audit.record(actor,"SETTING_DELETED","SETTING",id.toString(),"Deleted "+s.getCategory()+" / "+s.getConfigKey());
    }
    public List<MasterDataResponse> masterData(){return masterRepo.findAllByOrderByGroupNameAscSortOrderAscLabelAsc().stream().map(m->new MasterDataResponse(m.getId(),m.getGroupName(),m.getCode(),m.getLabel(),m.isActive(),m.getSortOrder())).toList();}
    @Transactional public void deleteMasterData(Long id){
        User actor=currentUserService.get(); MasterDataItem m=masterRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Master data not found"));
        m.setActive(false); masterRepo.save(m); audit.record(actor,"MASTER_DATA_REMOVED","MASTER_DATA",id.toString(),"Deactivated "+m.getGroupName()+" / "+m.getCode());
    }
    @Transactional public MasterDataResponse upsertMasterData(Long id, MasterDataRequest r){
        User actor=currentUserService.get(); MasterDataItem m = id==null ? new MasterDataItem() : masterRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Master data not found"));
        String before=id==null?"New record":m.getGroupName()+" / "+m.getCode()+" / "+m.getLabel()+" / active="+m.isActive();
        m.setGroupName(r.groupName().toUpperCase()); m.setCode(r.code().toUpperCase()); m.setLabel(r.label()); m.setActive(r.active()==null||r.active()); m.setSortOrder(r.sortOrder()==null?0:r.sortOrder()); masterRepo.save(m);
        audit.record(actor,id==null?"MASTER_DATA_CREATED":"MASTER_DATA_UPDATED","MASTER_DATA",m.getId().toString(),before+" -> "+m.getGroupName()+" / "+m.getCode()+" / "+m.getLabel()+" / active="+m.isActive());
        return new MasterDataResponse(m.getId(),m.getGroupName(),m.getCode(),m.getLabel(),m.isActive(),m.getSortOrder());
    }
}
