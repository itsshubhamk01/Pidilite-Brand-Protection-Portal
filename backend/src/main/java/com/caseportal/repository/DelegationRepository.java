package com.caseportal.repository; import com.caseportal.entity.Delegation; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface DelegationRepository extends JpaRepository<Delegation,Long>{ List<Delegation> findByActiveTrueOrderByEndDateAsc(); }
