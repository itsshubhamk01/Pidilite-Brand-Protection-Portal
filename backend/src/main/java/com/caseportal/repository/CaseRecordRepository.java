package com.caseportal.repository;

import com.caseportal.entity.CaseRecord;
import com.caseportal.entity.enums.CaseCategory;
import com.caseportal.entity.enums.CaseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Map;

import java.util.Optional;

public interface CaseRecordRepository extends JpaRepository<CaseRecord, Long>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<CaseRecord> {

    Optional<CaseRecord> findByCaseCode(String caseCode);

    Optional<CaseRecord> findByApiCorrelationId(String apiCorrelationId);

    @Query(value="select nextval('case_code_seq')", nativeQuery=true)
    long nextCaseNumber();

    Page<CaseRecord> findByCurrentQueueAndStatusNot(String currentQueue, CaseStatus excludedStatus, Pageable pageable);

    @Query("select c from CaseRecord c where c.requester.id = :requesterId and c.archived = false")
    Page<CaseRecord> findByRequesterId(@Param("requesterId") Long requesterId, Pageable pageable);

    @Query("select c from CaseRecord c where c.currentOwner.id = :ownerId and c.archived = false")
    Page<CaseRecord> findByCurrentOwnerId(@Param("ownerId") Long ownerId, Pageable pageable);

    @Query("select count(c) from CaseRecord c where c.category = :category and c.archived=false")
    long countByCategory(@Param("category") CaseCategory category);

    @Query("select count(c) from CaseRecord c where c.status = :status and c.archived=false")
    long countByStatus(@Param("status") CaseStatus status);

    @Query("select count(c) from CaseRecord c where c.archived=false")
    long countActiveTotal();

    @Query(value="select to_char(c.created_date,'YYYY-MM') as key, count(*) as value from case_record c where c.archived=false group by 1 order by 1", nativeQuery=true)
    List<Object[]> countByMonth();
    @Query(value="select c.source as key, count(*) as value from case_record c where c.archived=false group by c.source order by value desc", nativeQuery=true)
    List<Object[]> countBySource();
    @Query(value="select coalesce(u.full_name,'Unassigned') as key, count(*) as value from case_record c left join app_user u on u.id=c.current_owner_id where c.archived=false and c.current_queue <> 'RND' group by 1 order by value desc", nativeQuery=true)
    List<Object[]> countByAdmin();
    @Query(value="select coalesce(u.full_name,'Unassigned') as key, count(*) as value from case_record c left join app_user u on u.id=c.current_owner_id where c.archived=false and c.current_queue='RND' group by 1 order by value desc", nativeQuery=true)
    List<Object[]> countByRnd();
    @Query(value="select coalesce(avg(extract(epoch from (closed_date - created_date))/86400.0),0) from case_record where archived=false and closed_date is not null", nativeQuery=true)
    double averageClosureDays();

    @Query("select count(c) from CaseRecord c where c.status = 'CLOSED' and c.closedDate is not null and c.archived=false")
    long countClosed();

    @Query("select c from CaseRecord c where c.archived=false and " +
           "(:category is null or c.category = :category) and (:status is null or c.status = :status) and (:q is null or lower(c.caseCode) like lower(concat('%',:q,'%')) or lower(c.title) like lower(concat('%',:q,'%')) or lower(coalesce(c.description,'')) like lower(concat('%',:q,'%')) or lower(coalesce(c.product,'')) like lower(concat('%',:q,'%')) or lower(coalesce(c.brand,'')) like lower(concat('%',:q,'%')) or lower(coalesce(c.location,'')) like lower(concat('%',:q,'%')) or lower(c.requester.fullName) like lower(concat('%',:q,'%'))) and (:queue is null or c.currentQueue=:queue)")
    Page<CaseRecord> advancedSearch(@Param("q") String q,@Param("category") CaseCategory category,@Param("status") CaseStatus status,@Param("queue") String queue,Pageable pageable);


    @Query("select c from CaseRecord c where c.archived=false and (:category is null or c.category=:category) and (:status is null or c.status=:status) and (:q is null or lower(c.caseCode) like lower(concat('%',:q,'%')) or lower(c.title) like lower(concat('%',:q,'%')) or lower(coalesce(c.description,'')) like lower(concat('%',:q,'%')) or lower(coalesce(c.product,'')) like lower(concat('%',:q,'%')) or lower(coalesce(c.brand,'')) like lower(concat('%',:q,'%')) or lower(coalesce(c.location,'')) like lower(concat('%',:q,'%')) or lower(c.requester.fullName) like lower(concat('%',:q,'%')) or lower(coalesce(c.currentOwner.fullName,'')) like lower(concat('%',:q,'%'))) ")
    Page<CaseRecord> advancedSearchByCategory(@Param("q") String q, @Param("category") CaseCategory category, @Param("status") CaseStatus status, Pageable pageable);


    @Query("select c from CaseRecord c where c.archived=false and (:category is null or c.category=:category) and (:status is null or c.status=:status)")
    Page<CaseRecord> searchByCategory(@Param("category") CaseCategory category, @Param("status") CaseStatus status, Pageable pageable);

    @Query("select c from CaseRecord c where " +
           "(:category is null or c.category = :category) and " +
           "(:status is null or c.status = :status) and " +
           "(:queue is null or c.currentQueue = :queue) and " +
           "c.archived = false")
    Page<CaseRecord> search(@Param("category") CaseCategory category,
                             @Param("status") CaseStatus status,
                             @Param("queue") String queue,
                             Pageable pageable);
}
