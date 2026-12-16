package dk.aau.sw3.p32operate.presentation.controllers;

import dk.aau.sw3.p32operate.business.models.Notification;
import dk.aau.sw3.p32operate.business.models.NotificationType;
import dk.aau.sw3.p32operate.business.models.UserNotification;
import dk.aau.sw3.p32operate.business.services.interfaces.INotificationService;
import dk.aau.sw3.p32operate.business.services.interfaces.IUserService;
import dk.aau.sw3.p32operate.presentation.dto.NotificationDTO;
import dk.aau.sw3.p32operate.presentation.mappers.NotificationDTOMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class NotificationControllerTests {

    private INotificationService notificationService;
    private IUserService userService;
    private NotificationDTOMapper mapper;
    private NotificationController controller;

    private Principal principal;
    private ExtendedModelMap model;

    @BeforeEach
    void setUp() {
        notificationService = mock(INotificationService.class);
        userService = mock(IUserService.class);
        mapper = new NotificationDTOMapper();

        controller = new NotificationController(
                notificationService,
                mapper,
                userService
        );

        principal = mock(Principal.class);
        model = new ExtendedModelMap();

        when(userService.getCurrentUserId(principal)).thenReturn(1L);
    }

    @Test
    void testRetrieveNotifications() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 15, 14, 30);

        Notification first = new Notification(
                1,
                null,
                "Charge battery",
                "Electricity prices are low.",
                NotificationType.BATTERY_CHARGE_RECOMMENDED,
                createdAt
        );

        Notification second = new Notification(
                2,
                null,
                "Discharge battery",
                "Electricity prices are high.",
                NotificationType.BATTERY_DISCHARGE_RECOMMENDED,
                createdAt
        );

        UserNotification unreadNotification = new UserNotification(1L, first, false, null);

        UserNotification readNotification = new UserNotification(1L, second, true, createdAt);

        List<UserNotification> allNotifications = List.of(unreadNotification, readNotification);

        List<UserNotification> unreadNotifications = List.of(unreadNotification);

        when(notificationService.getNotifications(1L)).thenReturn(allNotifications);

        when(notificationService.getUnreadNotifications(1L)).thenReturn(unreadNotifications);

        String view = controller.notifications(model, principal);

        List<NotificationDTO> expectedAll = mapper.mapToDTOs(allNotifications);

        List<NotificationDTO> expectedUnread = mapper.mapToDTOs(unreadNotifications);

        assertThat(view).isEqualTo("notifications");

        assertThat(model.getAttribute("allUserNotifications")).isEqualTo(expectedAll);

        assertThat(model.getAttribute("unreadUserNotifications")).isEqualTo(expectedUnread);

        verify(userService).getCurrentUserId(principal);
        verify(notificationService).getNotifications(1L);
        verify(notificationService).getUnreadNotifications(1L);
    }

    @Test
    void testRetrieveEmptyNotifications() {
        when(notificationService.getNotifications(1L)).thenReturn(List.of());

        when(notificationService.getUnreadNotifications(1L)).thenReturn(List.of());

        String view = controller.notifications(model, principal);

        assertThat(view).isEqualTo("notifications");

        assertThat(model.getAttribute("allUserNotifications")).isEqualTo(List.of());

        assertThat(model.getAttribute("unreadUserNotifications")).isEqualTo(List.of());
    }
}
