package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.business.models.UserNotification;
import dk.aau.sw3.p32operate.business.services.interfaces.INotificationService;
import dk.aau.sw3.p32operate.presentation.dto.NotificationDTO;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.INotificationDTOMapper;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final INotificationService notificationService;
    private final INotificationDTOMapper notificationDTOMapper;

    public NotificationController(
            INotificationService notificationService,
            INotificationDTOMapper notificationDTOMapper
    ) {
        this.notificationService = notificationService;
        this.notificationDTOMapper = notificationDTOMapper;
    }

    // Retrieve notifications

    @GetMapping
    public List<NotificationDTO> getNotifications(
            Principal principal,
            @RequestParam(name = "read", required = false)
            Boolean read
    ) {

        Long userId = getCurrentUserId(principal);

        List<UserNotification> notifications;

        if (read == null) {

            notifications =
                    notificationService.getNotifications(userId);

        } else if (read) {

            notifications =
                    notificationService.getReadNotifications(userId);

        } else {

            notifications =
                    notificationService.getUnreadNotifications(userId);
        }

        return notificationDTOMapper.mapToDTOs(notifications);
    }

    // Retrieve unread notification count

    @GetMapping("/unread-count")
    public Map<String, Long> getUnreadCount(
            Principal principal
    ) {

        Long userId = getCurrentUserId(principal);

        long count =
                notificationService.getUnreadCount(userId);

        return Map.of("count", count);
    }

    // Mark one notification as read

    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable("id") Integer id,
            Principal principal
    ) {

        Long userId = getCurrentUserId(principal);

        notificationService.markAsRead(userId, id);

        return ResponseEntity.noContent().build();
    }

    // Mark all notifications as read

    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(
            Principal principal
    ) {

        Long userId = getCurrentUserId(principal);

        notificationService.markAllAsRead(userId);

        return ResponseEntity.noContent().build();
    }

    // Retrieve authenticated user's ID

    private Long getCurrentUserId(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        return notificationService.getUserIdByUsername(
                principal.getName()
        );
    }

    // Handle missing notifications

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(
            NoSuchElementException exception
    ) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", exception.getMessage()));
    }
}
