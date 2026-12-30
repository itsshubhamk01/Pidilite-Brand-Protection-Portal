package com.caseportal.repository; import com.caseportal.entity.RelatedCase; import java.util.*; import org.springframework.data.jpa.repository.JpaRepository;
public interface RelatedCaseRepository extends JpaRepository<RelatedCase,Long>{ List<RelatedCase> findByCaseRecordIdOrRelatedCaseId(Long a,Long b); }
