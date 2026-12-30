package com.caseportal.service;

import com.caseportal.dto.AdminDtos.*;
import com.caseportal.entity.User;
import com.caseportal.entity.enums.Role;
import com.caseportal.entity.enums.AccessPriority;
import com.caseportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class UserAdminService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SystemAuditService auditService;
    private final CurrentUserService currentUserService;

    public Page<UserResponse> list(String search, Role role, Boolean active, Pageable pageable) {
        String q = search == null ? null : search.trim();
        return userRepository.search(q, role, active, pageable).map(this::toResponse);
    }

    public UserDetailResponse get(Long id) { return toDetail(userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"))); }

    @Transactional
    public UserResponse create(CreateUserRequest r) {
        if (userRepository.findByEmail(r.email()).isPresent()) throw new IllegalArgumentException("Email already exists");
        if (userRepository.findByEmployeeId(r.employeeId()).isPresent()) throw new IllegalArgumentException("Employee ID already exists");
        User u = User.builder().employeeId(r.employeeId()).fullName(r.fullName()).email(r.email().toLowerCase())
                .passwordHash(passwordEncoder.encode(r.password())).role(r.role()).active(r.active() == null || r.active()).build();
        u = userRepository.save(u);
        auditService.record(currentUserService.get(), "USER_CREATED", "USER", u.getId().toString(), "Created user " + u.getEmail() + " as " + u.getRole());
        return toResponse(u);
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest r) {
        User actor=currentUserService.get();
        User u = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!u.getEmail().equalsIgnoreCase(r.email()) && userRepository.findByEmail(r.email()).isPresent()) throw new IllegalArgumentException("Email already exists");
        if (!u.getEmployeeId().equalsIgnoreCase(r.employeeId()) && userRepository.findByEmployeeId(r.employeeId()).isPresent()) throw new IllegalArgumentException("Employee ID already exists");
        if (u.getId().equals(actor.getId()) && Boolean.FALSE.equals(r.active())) throw new IllegalArgumentException("You cannot deactivate your own account");
        u.setEmployeeId(r.employeeId()); u.setFullName(r.fullName()); u.setEmail(r.email().toLowerCase()); u.setRole(r.role());
        if (r.active()!=null) u.setActive(r.active());
        userRepository.save(u);
        auditService.record(actor, "USER_UPDATED", "USER", id.toString(), "Updated user " + u.getEmail());
        return toResponse(u);
    }

    @Transactional
    public UserResponse setStatus(Long id, boolean active) {
        User actor=currentUserService.get();
        User u=userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (u.getId().equals(actor.getId()) && !active) throw new IllegalArgumentException("You cannot deactivate your own account");
        u.setActive(active); userRepository.save(u);
        auditService.record(actor, active ? "USER_ACTIVATED" : "USER_DEACTIVATED", "USER", id.toString(), (active?"Activated ":"Deactivated ")+u.getEmail());
        return toResponse(u);
    }

    @Transactional
    public void remove(Long id) {
        User actor=currentUserService.get();
        User u=userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (u.getId().equals(actor.getId())) throw new IllegalArgumentException("You cannot remove your own account");
        u.setActive(false); userRepository.save(u);
        auditService.record(actor, "USER_REMOVED", "USER", id.toString(), "Removed access for " + u.getEmail());
    }

    @Transactional
    public void resetPassword(Long id, String password) {
        User actor=currentUserService.get();
        User u=userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        u.setPasswordHash(passwordEncoder.encode(password)); userRepository.save(u);
        auditService.record(actor, "USER_PASSWORD_RESET", "USER", id.toString(), "Reset password for " + u.getEmail());
    }

    private UserResponse toResponse(User u){ return new UserResponse(u.getId(),u.getEmployeeId(),u.getFullName(),u.getEmail(),u.getRole(),priority(u.getRole()).name(),scope(u.getRole()),u.isActive(),u.getCreatedDate(),u.getLastLoginDate()); }
    private UserDetailResponse toDetail(User u){ return new UserDetailResponse(u.getId(),u.getEmployeeId(),u.getFullName(),u.getEmail(),u.getRole(),priority(u.getRole()).name(),scope(u.getRole()),u.isActive(),u.getCreatedDate(),u.getLastLoginDate()); }
    private AccessPriority priority(Role role){
        return switch(role){
            case SUPER_ADMIN -> AccessPriority.P0_CRITICAL;
            case COPYCAT_ADMIN, COUNTERFEIT_ADMIN -> AccessPriority.P1_OPERATIONAL;
            case RND -> AccessPriority.P2_SPECIALIST;
            case VIEWER -> AccessPriority.P3_REQUESTER;
        };
    }
    private String scope(Role role){
        return switch(role){
            case SUPER_ADMIN -> "All cases + administration";
            case COPYCAT_ADMIN -> "Copycat queue + Copycat actions";
            case COUNTERFEIT_ADMIN -> "Counterfeit queue + Counterfeit actions";
            case RND -> "Assigned R&D cases only";
            case VIEWER -> "Own submitted cases only";
        };
    }
}
