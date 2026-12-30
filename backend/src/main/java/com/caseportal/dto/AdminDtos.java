package com.caseportal.dto;

import com.caseportal.entity.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class AdminDtos {
    public record UserResponse(
            Long id, String employeeId, String fullName, String email, Role role,
            String accessPriority, String accessScope, boolean active, LocalDateTime createdDate, LocalDateTime lastLoginDate) {}

    public record UserDetailResponse(
            Long id, String employeeId, String fullName, String email, Role role,
            String accessPriority, String accessScope, boolean active, LocalDateTime createdDate, LocalDateTime lastLoginDate) {}

    public record CreateUserRequest(
            @NotBlank @Size(max = 64) String employeeId,
            @NotBlank @Size(max = 150) String fullName,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(min = 8, max = 128) String password,
            @NotNull Role role,
            Boolean active) {}

    public record UpdateUserRequest(
            @NotBlank @Size(max = 64) String employeeId,
            @NotBlank @Size(max = 150) String fullName,
            @NotBlank @Email @Size(max = 150) String email,
            @NotNull Role role,
            Boolean active) {}

    public record ResetPasswordRequest(
            @NotBlank @Size(min = 8, max = 128) String newPassword) {}

    public record StatusRequest(@NotNull Boolean active) {}

    public record ConfigItemResponse(
            Long id, String category, String configKey, String configValue,
            boolean secret, String description, LocalDateTime updatedDate) {}

    public record ConfigUpdateRequest(
            @NotBlank String configValue,
            Boolean secret,
            String description) {}

    public record MasterDataResponse(
            Long id, String groupName, String code, String label,
            boolean active, int sortOrder) {}

    public record MasterDataRequest(
            @NotBlank String groupName,
            @NotBlank String code,
            @NotBlank String label,
            Boolean active,
            Integer sortOrder) {}

    public record SystemAuditResponse(
            Long id, Long actorId, String actorName, String action,
            String entityType, String entityId, String summary,
            LocalDateTime createdDate) {}
}
