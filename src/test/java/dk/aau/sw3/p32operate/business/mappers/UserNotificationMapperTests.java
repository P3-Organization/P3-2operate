package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.models.Notification;
import dk.aau.sw3.p32operate.business.models.NotificationType;
import dk.aau.sw3.p32operate.business.models.UserNotification;
import dk.aau.sw3.p32operate.dataAccess.entities.NotificationEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.UserEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.UserNotificationEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.UserNotificationId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class UserNotificationMapperTests {

    private final UserNotificationMapper mapper = new UserNotificationMapper(new NotificationMapper());

    private final LocalDateTime createdAt = LocalDateTime.of(2026, 12, 15, 14, 30);
    private final LocalDateTime readAt = LocalDateTime.of(2026, 12, 15, 15, 0);

    private UserEntity userEntity;
    private NotificationEntity notificationEntity;

    @BeforeEach
    void setUp() {
        userEntity = mock(UserEntity.class);

        when(userEntity.getId()).thenReturn(1L);

        notificationEntity = new NotificationEntity(
                10,
                null,
                "Charge battery",
                "Electricity prices are low.",
                NotificationType.BATTERY_CHARGE_RECOMMENDED,
                createdAt
        );
    }

    @Test
    void testMapUnreadEntityToUserNotification() {
        UserNotificationEntity entity = new UserNotificationEntity(
                new UserNotificationId(1L, 10),
                userEntity,
                notificationEntity,
                false,
                null
        );

        UserNotification result = mapper.mapFromEntityToUserNotification(entity);

        assertThat(result.getUserId()).isEqualTo(1L);
        assertThat(result.isRead()).isFalse();
        assertThat(result.getReadAt()).isNull();

        assertThat(result.getNotification().getId()).isEqualTo(10);
        assertThat(result.getNotification().getTitle()).isEqualTo("Charge battery");
    }

    @Test
    void testMapReadEntityToUserNotification() {
        UserNotificationEntity entity = new UserNotificationEntity(
                new UserNotificationId(1L, 10),
                userEntity,
                notificationEntity,
                true,
                readAt
        );

        UserNotification result = mapper.mapFromEntityToUserNotification(entity);

        assertThat(result.getUserId()).isEqualTo(1L);
        assertThat(result.isRead()).isTrue();
        assertThat(result.getReadAt()).isEqualTo(readAt);
        assertThat(result.getNotification().getId()).isEqualTo(10);
    }

    @Test
    void testMapFromUserNotificationToEntity() {
        Notification notification = new Notification(
                10,
                null,
                "Charge battery",
                "Electricity prices are low.",
                NotificationType.BATTERY_CHARGE_RECOMMENDED,
                createdAt
        );

        UserNotification userNotification = new UserNotification(
                1L,
                notification,
                true,
                readAt
        );

        UserNotificationEntity result =
                mapper.mapFromUserNotificationToEntity(
                        userNotification,
                        userEntity,
                        notificationEntity
                );

        assertThat(result.getId().getUserId()).isEqualTo(1L);
        assertThat(result.getId().getNotificationId()).isEqualTo(10);

        assertThat(result.getUser()).isEqualTo(userEntity);
        assertThat(result.getNotification()).isEqualTo(notificationEntity);

        assertThat(result.isRead()).isTrue();
        assertThat(result.getReadAt()).isEqualTo(readAt);
    }

    @Test
    void testMapFromMultipleEntitiesToUserNotifications() {
        UserNotificationEntity first = new UserNotificationEntity(
                new UserNotificationId(1L, 10),
                userEntity,
                notificationEntity,
                false,
                null
        );

        UserNotificationEntity second = new UserNotificationEntity(
                new UserNotificationId(2L, 10),
                new UserEntity(),
                notificationEntity,
                true,
                readAt
        );

        List<UserNotification> results =
                mapper.mapFromMultipleEntitiesToUserNotifications(List.of(first, second));

        assertThat(results.size()).isEqualTo(2);

        assertThat(results.get(0).getUserId()).isEqualTo(1L);
        assertThat(results.get(0).isRead()).isFalse();
        assertThat(results.get(0).getReadAt()).isNull();

        assertThat(results.get(1).getUserId()).isEqualTo(2L);
        assertThat(results.get(1).isRead()).isTrue();
        assertThat(results.get(1).getReadAt()).isEqualTo(readAt);
    }

    @Test
    void testMapEmptyList() {
        List<UserNotification> results = mapper.mapFromMultipleEntitiesToUserNotifications(List.of());

        assertThat(results).isEmpty();
    }

    @Test
    void testMapNullList() {
        List<UserNotification> results = mapper.mapFromMultipleEntitiesToUserNotifications(null);

        assertThat(results).isEmpty();
    }
}

