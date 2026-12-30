package com.caseportal.controller;

import com.caseportal.entity.Notification;
import com.caseportal.repository.NotificationRepository;
import com.caseportal.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;

@org.springframework.transaction.annotation.Transactional
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationRepository repository;
    private final CurrentUserService currentUserService;

    @GetMapping
    public List<Notice> list() {
        return repository.findTop50ByUserIdOrderByCreatedDateDesc(currentUserService.get().getId()).stream().map(this::dto).toList();
    }

    @PatchMapping("/{id}/read")
    public Notice markRead(@PathVariable Long id) {
        Notification n=repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        if(!n.getUser().getId().equals(currentUserService.get().getId())) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN);
        n.setReadFlag(true); return dto(repository.save(n));
    }

    public record Notice(Long id,Long caseId,String eventType,String message,boolean readFlag,java.time.LocalDateTime createdDate){}
    private Notice dto(Notification n){return new Notice(n.getId(),n.getCaseRecord()==null?null:n.getCaseRecord().getId(),n.getEventType(),n.getMessage(),n.isReadFlag(),n.getCreatedDate());}
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        Notification n=repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        if(!n.getUser().getId().equals(currentUserService.get().getId())) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN);
        repository.delete(n);
    }
}
