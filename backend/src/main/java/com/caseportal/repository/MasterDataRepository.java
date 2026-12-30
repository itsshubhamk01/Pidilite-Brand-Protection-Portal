package com.caseportal.repository;
import com.caseportal.entity.MasterDataItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface MasterDataRepository extends JpaRepository<MasterDataItem, Long> {
    List<MasterDataItem> findAllByOrderByGroupNameAscSortOrderAscLabelAsc();
    Optional<MasterDataItem> findByGroupNameAndCode(String groupName, String code);
}
