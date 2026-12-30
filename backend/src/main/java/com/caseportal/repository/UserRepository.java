package com.caseportal.repository;

import com.caseportal.entity.User;
import com.caseportal.entity.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findFirstByRoleAndActiveTrueOrderByIdAsc(Role role);
    Optional<User> findByEmployeeId(String employeeId);
    List<User> findAllByRoleAndActiveTrue(Role role);

    @Query("""
           select u from User u
           where (:q is null or :q = '' or
                  lower(u.fullName) like lower(concat('%', :q, '%')) or
                  lower(u.email) like lower(concat('%', :q, '%')) or
                  lower(u.employeeId) like lower(concat('%', :q, '%')))
             and (:role is null or u.role = :role)
             and (:active is null or u.active = :active)
           order by u.fullName asc
           """)
    Page<User> search(@Param("q") String q, @Param("role") Role role, @Param("active") Boolean active, Pageable pageable);
}
