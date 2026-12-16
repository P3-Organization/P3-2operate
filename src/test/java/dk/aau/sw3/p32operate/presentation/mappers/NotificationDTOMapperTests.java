package dk.aau.sw3.p32operate.presentation.mappers;

import dk.aau.sw3.p32operate.business.models.Notification;
import dk.aau.sw3.p32operate.business.models.NotificationType;
import dk.aau.sw3.p32operate.business.models.UserNotification;
import dk.aau.sw3.p32operate.presentation.dto.NotificationDTO;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationDTOMapperTests {

    private final NotificationDTOMapper mapper = new NotificationDTOMapper();

    private final LocalDateTime createdAt = LocalDateTime.of(2026, 12, 15, 14, 30);

    private final LocalDateTime readAt = LocalDateTime.of(2026, 12, 15, 15, 0);

    @Test
    void testMapUnreadNotificationToDTO() {
        Notification notification = new Notification(
                1,
                2,
                "Temperature too high",
                "Room 2 is too hot.",
                NotificationType.TEMPERATURE_TOO_HIGH,
                createdAt
        );

        UserNotification userNotification = new UserNotification(
                1L,
                notification,
                false,
                null
        );

        NotificationDTO dto = mapper.mapToDTO(userNotification);

        assertThat(dto.id()).isEqualTo(1);
        assertThat(dto.roomId()).isEqualTo(2);
        assertThat(dto.title()).isEqualTo("Temperature too high");
        assertThat(dto.message()).isEqualTo("Room 2 is too hot.");
        assertThat(dto.type()).isEqualTo(NotificationType.TEMPERATURE_TOO_HIGH);
        assertThat(dto.createdAt()).isEqualTo(createdAt);
        assertThat(dto.read()).isFalse();
        assertThat(dto.readAt()).isNull();
    }

    @Test
    void testMapReadNotificationToDTO() {
        Notification notification = new Notification(
                1,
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

        NotificationDTO dto = mapper.mapToDTO(userNotification);

        assertThat(dto.id()).isEqualTo(1);
        assertThat(dto.roomId()).isNull();
        assertThat(dto.title()).isEqualTo("Charge battery");
        assertThat(dto.message()).isEqualTo("Electricity prices are low.");
        assertThat(dto.type()).isEqualTo(NotificationType.BATTERY_CHARGE_RECOMMENDED);
        assertThat(dto.createdAt()).isEqualTo(createdAt);
        assertThat(dto.read()).isTrue();
        assertThat(dto.readAt()).isEqualTo(readAt);
    }

    @Test
    void testMapMultipleNotificationsToDTOs() {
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

        UserNotification firstUserNotification = new UserNotification(1L, first, false, null);

        UserNotification secondUserNotification = new UserNotification(1L, second, true, readAt);

        List<NotificationDTO> dtos = mapper.mapToDTOs(
                List.of(firstUserNotification, secondUserNotification)
        );

        assertThat(dtos.size()).isEqualTo(2);

        assertThat(dtos.get(0).id()).isEqualTo(1);
        assertThat(dtos.get(0).title()).isEqualTo("Charge battery");
        assertThat(dtos.get(0).read()).isFalse();
        assertThat(dtos.get(0).readAt()).isNull();

        assertThat(dtos.get(1).id()).isEqualTo(2);
        assertThat(dtos.get(1).title()).isEqualTo("Discharge battery");
        assertThat(dtos.get(1).read()).isTrue();
        assertThat(dtos.get(1).readAt()).isEqualTo(readAt);
    }

    @Test
    void testMapEmptyList() {
        List<NotificationDTO> dtos = mapper.mapToDTOs(List.of());

        assertThat(dtos).isEmpty();
    }
}
