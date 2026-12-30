package com.caseportal.repository; import com.caseportal.entity.SlaTimer; import java.util.*; import org.springframework.data.jpa.repository.JpaRepository;
public interface SlaTimerRepository extends JpaRepository<SlaTimer,Long>{ List<SlaTimer> findByCaseRecordIdOrderByDueDateAsc(Long id); }
