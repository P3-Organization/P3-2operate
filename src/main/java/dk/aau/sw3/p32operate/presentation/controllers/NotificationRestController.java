package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.business.models.UserNotification;
import dk.aau.sw3.p32operate.business.services.interfaces.INotificationService;
import dk.aau.sw3.p32operate.presentation.dto.NotificationDTO;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.INotificationDTOMapper;
import dk.aau.sw3.p32operate.business.services.interfaces.IUserService;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
public class NotificationRestController {

    private final INotificationService notificationService;
    private final INotificationDTOMapper notificationDTOMapper;
    private final IUserService userService;

    public NotificationRestController(
            INotificationService notificationService,
            INotificationDTOMapper notificationDTOMapper,
            IUserService userService
    ) {
        this.notificationService = notificationService;
        this.notificationDTOMapper = notificationDTOMapper;
        this.userService = userService;
    }

    // Retrieve notifications
    @GetMapping("/api/v1/notifications")
    public List<NotificationDTO> getNotifications(
            Principal principal,
            @RequestParam(name = "read", required = false)
            Boolean read
    ) {

        Long userId = userService.getCurrentUserId(principal);

        List<UserNotification> notifications;

        if (read == null) {

            notifications = notificationService.getNotifications(userId);

        } else if (read) {

            notifications = notificationService.getReadNotifications(userId);

        } else {

            notifications = notificationService.getUnreadNotifications(userId);
        }

        return notificationDTOMapper.mapToDTOs(notifications);
    }



    @GetMapping("/api/v1/notifications/unread-count")
    public Map<String, Long> getUnreadCount(Principal principal) {
        Long userId = userService.getCurrentUserId(principal);

        long count = notificationService.getUnreadCount(userId);

        return Map.of("count", count);
    }



    @PatchMapping("/api/v1/notifications/{id}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable("id") Integer id,
            Principal principal
    ) {
        Long userId = userService.getCurrentUserId(principal);

        notificationService.markAsRead(userId, id);

        return ResponseEntity.noContent().build();
    }



    @PatchMapping("/api/v1/notifications/read-all")
    public ResponseEntity<Void> markAllAsRead(Principal principal) {

        Long userId = userService.getCurrentUserId(principal);

        notificationService.markAllAsRead(userId);

        return ResponseEntity.noContent().build();
    }
}
