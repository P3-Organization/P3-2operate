package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.business.models.UserNotification;
import dk.aau.sw3.p32operate.business.services.interfaces.INotificationService;
import dk.aau.sw3.p32operate.business.services.interfaces.IUserService;
import dk.aau.sw3.p32operate.presentation.dto.NotificationDTO;
import dk.aau.sw3.p32operate.presentation.mappers.interfaces.INotificationDTOMapper;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


import java.security.Principal;
import java.util.List;


@Controller
public class NotificationController {

    private final INotificationService notificationService;
    private final INotificationDTOMapper notificationDTOMapper;
    private final IUserService userService;

    public NotificationController(
            INotificationService notificationService,
            INotificationDTOMapper notificationDTOMapper,
            IUserService userService
    ) {
        this.notificationService = notificationService;
        this.notificationDTOMapper = notificationDTOMapper;
        this.userService = userService;
    }

    // Retrieve notifications

    @GetMapping("/notifications")
    public String notifications(Model model, Principal principal) {

        Long userId = userService.getCurrentUserId(principal);

        List<UserNotification> allUserNotifications = notificationService.getNotifications(userId);
        List<NotificationDTO> allNotificationDTOS = notificationDTOMapper.mapToDTOs(allUserNotifications);

        List<UserNotification> unreadUserNotifications = notificationService.getUnreadNotifications(userId);
        List<NotificationDTO> unreadNotificationDTOS = notificationDTOMapper.mapToDTOs(unreadUserNotifications);

        model.addAttribute("allUserNotifications", allNotificationDTOS);
        model.addAttribute("unreadUserNotifications", unreadNotificationDTOS);
        return "notifications";
    }
}
