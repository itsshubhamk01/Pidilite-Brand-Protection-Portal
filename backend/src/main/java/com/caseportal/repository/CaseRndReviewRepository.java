package com.caseportal.repository;

import com.caseportal.entity.CaseRndReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CaseRndReviewRepository extends JpaRepository<CaseRndReview, Long> {
    List<CaseRndReview> findByCaseRecordIdOrderByCycleNumberDesc(Long caseId);
    Optional<CaseRndReview> findFirstByCaseRecordIdAndReviewStatusOrderByCycleNumberDesc(Long caseId, String status);
}
