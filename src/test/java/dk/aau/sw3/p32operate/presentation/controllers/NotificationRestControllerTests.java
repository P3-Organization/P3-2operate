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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class NotificationRestControllerTests {

    private INotificationService notificationService;
    private IUserService userService;
    private NotificationRestController controller;

    private Principal principal;

    private UserNotification readNotification;
    private UserNotification unreadNotification;

    @BeforeEach
    void setUp() {
        notificationService = mock(INotificationService.class);
        userService = mock(IUserService.class);

        controller = new NotificationRestController(
                notificationService,
                new NotificationDTOMapper(),
                userService
        );

        principal = mock(Principal.class);

        when(userService.getCurrentUserId(principal)).thenReturn(1L);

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

        unreadNotification = new UserNotification(
                1L,
                first,
                false,
                null
        );

        readNotification = new UserNotification(
                1L,
                second,
                true,
                createdAt.plusMinutes(10)
        );
    }

    @Test
    void testGetAllNotifications() {
        when(notificationService.getNotifications(1L)).thenReturn(List.of(unreadNotification, readNotification));

        List<NotificationDTO> result = controller.getNotifications(principal, null);

        assertThat(result).hasSize(2);

        assertThat(result.get(0).id()).isEqualTo(1);
        assertThat(result.get(0).read()).isFalse();

        assertThat(result.get(1).id()).isEqualTo(2);
        assertThat(result.get(1).read()).isTrue();

        verify(notificationService).getNotifications(1L);
    }

    @Test
    void testGetReadNotifications() {
        when(notificationService.getReadNotifications(1L)).thenReturn(List.of(readNotification));

        List<NotificationDTO> result = controller.getNotifications(principal, true);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().id()).isEqualTo(2);
        assertThat(result.getFirst().read()).isTrue();
        assertThat(result.getFirst().readAt()).isNotNull();

        verify(notificationService).getReadNotifications(1L);
    }

    @Test
    void testGetUnreadNotifications() {
        when(notificationService.getUnreadNotifications(1L)).thenReturn(List.of(unreadNotification));

        List<NotificationDTO> result = controller.getNotifications(principal, false);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().id()).isEqualTo(1);
        assertThat(result.getFirst().read()).isFalse();
        assertThat(result.getFirst().readAt()).isNull();

        verify(notificationService).getUnreadNotifications(1L);
    }

    @Test
    void testGetUnreadCount() {
        when(notificationService.getUnreadCount(1L)).thenReturn(3L);

        Map<String, Long> result = controller.getUnreadCount(principal);

        assertThat(result.get("count")).isEqualTo(3L);

        verify(notificationService).getUnreadCount(1L);
    }

    @Test
    void testMarkNotificationAsRead() {
        ResponseEntity<Void> response = controller.markAsRead(1, principal);

        verify(notificationService).markAsRead(1L, 1);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        assertThat(response.getBody()).isNull();
    }

    @Test
    void testMarkAllNotificationsAsRead() {
        ResponseEntity<Void> response = controller.markAllAsRead(principal);

        verify(notificationService).markAllAsRead(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        assertThat(response.getBody()).isNull();
    }
}

