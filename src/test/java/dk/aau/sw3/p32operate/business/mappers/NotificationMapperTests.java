package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.models.Notification;
import dk.aau.sw3.p32operate.business.models.NotificationType;
import dk.aau.sw3.p32operate.dataAccess.entities.NotificationEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationMapperTests {

    private final NotificationMapper mapper = new NotificationMapper();

    private final LocalDateTime createdAt = LocalDateTime.of(2026, 12, 15, 14, 30);

    @Test
    void testMapFromEntityToNotification() {
        RoomEntity room = new RoomEntity(1, "Room 1", null);

        NotificationEntity entity = new NotificationEntity(
                1,
                room,
                "Temperature too high",
                "Room 1 is too hot.",
                NotificationType.TEMPERATURE_TOO_HIGH,
                createdAt
        );

        Notification notification = mapper.mapFromEntityToNotification(entity);

        assertThat(notification.getId()).isEqualTo(1);
        assertThat(notification.getRoomId()).isEqualTo(1);
        assertThat(notification.getTitle()).isEqualTo("Temperature too high");
        assertThat(notification.getMessage()).isEqualTo("Room 1 is too hot.");
        assertThat(notification.getType()).isEqualTo(NotificationType.TEMPERATURE_TOO_HIGH);
        assertThat(notification.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void testMapEntityWithoutRoom() {
        NotificationEntity entity = new NotificationEntity(
                1,
                null,
                "Charge battery",
                "Electricity prices are low.",
                NotificationType.BATTERY_CHARGE_RECOMMENDED,
                createdAt
        );

        Notification notification = mapper.mapFromEntityToNotification(entity);

        assertThat(notification.getRoomId()).isNull();
        assertThat(notification.getType()).isEqualTo(NotificationType.BATTERY_CHARGE_RECOMMENDED);
    }

    @Test
    void testMapFromNotificationToEntity() {
        RoomEntity room = new RoomEntity(1, "Room 1", null);

        Notification notification = new Notification(
                null,
                1,
                "Temperature too high",
                "Room 1 is too hot.",
                NotificationType.TEMPERATURE_TOO_HIGH,
                createdAt
        );

        NotificationEntity entity = mapper.mapFromNotificationToEntity(notification, room);

        assertThat(entity.getId()).isNull();
        assertThat(entity.getRoom()).isEqualTo(room);
        assertThat(entity.getTitle()).isEqualTo("Temperature too high");
        assertThat(entity.getMessage()).isEqualTo("Room 1 is too hot.");
        assertThat(entity.getType()).isEqualTo(NotificationType.TEMPERATURE_TOO_HIGH);
        assertThat(entity.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void testMapFromMultipleEntitiesToNotifications() {
        NotificationEntity first = new NotificationEntity(
                1,
                null,
                "Charge battery",
                "Electricity prices are low.",
                NotificationType.BATTERY_CHARGE_RECOMMENDED,
                createdAt
        );

        NotificationEntity second = new NotificationEntity(
                2,
                null,
                "Discharge battery",
                "Electricity prices are high.",
                NotificationType.BATTERY_DISCHARGE_RECOMMENDED,
                createdAt
        );

        List<Notification> notifications =
                mapper.mapFromMultipleEntitiesToNotifications(List.of(first, second));

        assertThat(notifications.size()).isEqualTo(2);

        assertThat(notifications.get(0).getId()).isEqualTo(1);
        assertThat(notifications.get(0).getTitle()).isEqualTo("Charge battery");

        assertThat(notifications.get(1).getId()).isEqualTo(2);
        assertThat(notifications.get(1).getTitle()).isEqualTo("Discharge battery");
    }

    @Test
    void testMapEmptyList() {
        List<Notification> notifications = mapper.mapFromMultipleEntitiesToNotifications(List.of());

        assertThat(notifications).isEmpty();
    }

    @Test
    void testMapNullList() {
        List<Notification> notifications = mapper.mapFromMultipleEntitiesToNotifications(null);

        assertThat(notifications).isEmpty();
    }
}

