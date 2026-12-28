package com.plms.notification.web;

import com.plms.common.security.CurrentUser;
import com.plms.notification.dto.NotificationDtos.*;
import com.plms.notification.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('LOAN_OFFICER','CREDIT_ANALYST','DOCUMENT_VERIFIER','LOAN_APPROVER','FINANCE_OFFICER','ADMIN')")
    public ResponseEntity<NotificationResponse> create(@Valid @RequestBody CreateNotificationRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<NotificationResponse> mine() {
        return service.listForUser(CurrentUser.id());
    }

    @GetMapping("/unread-count")
    @PreAuthorize("hasRole('CUSTOMER')")
    public UnreadCountResponse unread() {
        return new UnreadCountResponse(service.unreadCount(CurrentUser.id()));
    }

    @PostMapping("/{id}/read")
    @PreAuthorize("hasRole('CUSTOMER')")
    public MessageResponse markRead(@PathVariable String id) {
        service.markRead(id, CurrentUser.id());
        return new MessageResponse("Marked as read.");
    }
}
