package com.caseportal.repository;
import com.caseportal.entity.SystemSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface SystemSettingRepository extends JpaRepository<SystemSetting, Long> {
    List<SystemSetting> findAllByOrderByCategoryAscConfigKeyAsc();
    List<SystemSetting> findByCategoryOrderByConfigKeyAsc(String category);
    Optional<SystemSetting> findByCategoryAndConfigKey(String category, String configKey);
}
