package com.caseportal.repository; import com.caseportal.entity.IntegrationTransaction; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface IntegrationTransactionRepository extends JpaRepository<IntegrationTransaction,Long>{ List<IntegrationTransaction> findTop100ByOrderByCreatedDateDesc(); }
