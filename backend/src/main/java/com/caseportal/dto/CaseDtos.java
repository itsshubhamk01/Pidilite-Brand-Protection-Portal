package com.caseportal.dto;

import com.caseportal.entity.enums.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class CaseDtos {
 public record CreateCaseRequest(@NotNull CaseCategory category,@NotBlank @jakarta.validation.constraints.Size(max=200) String title,@NotBlank @jakarta.validation.constraints.Size(max=12000) String description,Priority priority,@jakarta.validation.constraints.Size(max=100) String externalReferenceId,@jakarta.validation.constraints.Size(max=100) String apiCorrelationId,@jakarta.validation.constraints.Size(max=120) String subcategory,@jakarta.validation.constraints.Size(max=120) String issueType,@jakarta.validation.constraints.Size(max=150) String product,@jakarta.validation.constraints.Size(max=150) String brand,@jakarta.validation.constraints.Size(max=150) String location,@jakarta.validation.constraints.Size(max=40) String confidentiality,@jakarta.validation.constraints.Size(max=12000) String metadataJson) {}
 public record ReasonRequest(@NotBlank String reason) {}
 public record UpdateCaseRequest(@NotBlank String title,String description,@NotNull Priority priority,String subcategory,String issueType,String product,String brand,String location,String confidentiality,String metadataJson) {}
 public record TransferRequest(@NotNull CaseCategory newCategory,@NotBlank String reason) {}
 public record CaseSummaryResponse(Long id,String caseCode,CaseCategory category,CaseStatus status,Priority priority,String title,String requesterName,String currentOwnerName,String currentQueue,LocalDateTime createdDate,LocalDateTime updatedDate) {}
 public record CaseDetailResponse(Long id,String caseCode,CaseCategory category,CaseCategory originalCategory,CaseSource source,CaseStatus status,Priority priority,String title,String description,String requesterName,String requesterEmail,String requesterEmployeeId,String currentOwnerName,String currentOwnerEmail,String currentQueue,String rejectionReason,String bypassReason,String transferReason,LocalDateTime createdDate,LocalDateTime updatedDate,LocalDateTime closedDate,boolean archived,String subcategory,String issueType,String product,String brand,String location,String confidentiality,String priorityReason,boolean priorityOverridden,LocalDateTime acknowledgedDate,LocalDateTime slaDueDate,String metadataJson,String rndReviewStatus,String rndFindings,String rndRecommendation,LocalDateTime rndReviewedDate,String actionOutcome,LocalDateTime actionCompletedDate) {}
 public record CommentRequest(@NotBlank String body,@NotNull Stage stage,Visibility visibility) {}
 public record RndReviewRequest(@NotBlank String findings,@NotBlank String recommendation,String qualityOutcome,String comments) {}
 public record ActionRequest(@NotBlank String actionType,@NotBlank String actionStatus,@NotBlank String outcome,String notes) {}
 public record UpdateCommentRequest(@NotBlank String body,@NotNull Stage stage,Visibility visibility,String amendmentReason) {}
 public record CommentResponse(Long id,String authorName,String stage,String body,LocalDateTime createdDate,Long authorId,String visibility,int versionNumber,boolean deletedFlag) {}
 public record RndReviewResponse(Long id,int cycleNumber,String reviewerName,String reviewStatus,String findings,String recommendation,String qualityOutcome,String comments,LocalDateTime startedDate,LocalDateTime returnedDate) {}
 public record ActionResponse(Long id,int attemptNumber,String performedBy,String actionType,String actionStatus,String outcome,String notes,LocalDateTime performedDate) {}
 public record DocumentResponse(Long id,String fileName,String stage,String documentType,int version,String uploaderName,LocalDateTime uploadDate,String confidentiality,String classification,String scanStatus,boolean removedFlag,String checksum) {}
 public record AuditEntryResponse(Long id,String actorName,String action,String fieldName,String oldValue,String newValue,String stage,LocalDateTime createdDate) {}
}
