package com.caseportal.service;

import com.caseportal.entity.CaseRecord;
import com.caseportal.entity.Notification;
import com.caseportal.entity.User;
import com.caseportal.entity.enums.CaseCategory;
import com.caseportal.entity.enums.NotificationChannel;
import com.caseportal.entity.enums.Role;
import com.caseportal.repository.NotificationRepository;
import com.caseportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository repo;
    private final UserRepository users;
    private final org.springframework.context.ApplicationEventPublisher events;

    public Notification notify(User user, CaseRecord c, String event, String message, NotificationChannel channel) {
        if (user == null) return null;
        Notification n = Notification.builder()
                .user(user)
                .caseRecord(c)
                .eventType(event)
                .message(message)
                .channel(channel == null ? NotificationChannel.PORTAL : channel)
                .deliveryStatus("DELIVERED")
                .retryCount(0)
                .correlationId(UUID.randomUUID().toString())
                .build();
        Notification saved=repo.save(n); events.publishEvent(new LiveEvents.Changed(user.getId())); return saved;
    }

    /**
     * Send the event to the requester, the current owner, and—when a new case is
     * submitted—to every active admin in the appropriate business queue. This
     * makes the local demo behave like a real queue-driven intake process.
     */
    public void caseEvent(CaseRecord c, String event, String message) {
        notify(c.getRequester(), c, event, message, NotificationChannel.PORTAL);
        if (c.getCurrentOwner() != null && !c.getCurrentOwner().getId().equals(c.getRequester().getId())) {
            notify(c.getCurrentOwner(), c, event, message, NotificationChannel.PORTAL);
        }
        {
            users.findAllByRoleAndActiveTrue(Role.SUPER_ADMIN).forEach(u->{if(!u.getId().equals(c.getRequester().getId())&&(c.getCurrentOwner()==null||!u.getId().equals(c.getCurrentOwner().getId())))notify(u,c,event,message,NotificationChannel.PORTAL);});
            Role queueRole = c.getCategory() == CaseCategory.COPYCAT ? Role.COPYCAT_ADMIN : Role.COUNTERFEIT_ADMIN;
            users.findAllByRoleAndActiveTrue(queueRole)
                    .forEach(u -> {
                        if (!u.getId().equals(c.getRequester().getId()) && (c.getCurrentOwner() == null || !u.getId().equals(c.getCurrentOwner().getId()))) {
                            notify(u, c, event, message, NotificationChannel.PORTAL);
                        }
                    });
        }
    }
}
