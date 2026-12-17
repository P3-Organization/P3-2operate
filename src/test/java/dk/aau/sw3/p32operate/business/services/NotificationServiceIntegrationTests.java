
package dk.aau.sw3.p32operate.business.services;

import dk.aau.sw3.p32operate.business.mappers.NotificationMapper;
import dk.aau.sw3.p32operate.business.mappers.UserNotificationMapper;
import dk.aau.sw3.p32operate.business.models.Notification;
import dk.aau.sw3.p32operate.business.models.NotificationType;
import dk.aau.sw3.p32operate.business.models.UserNotification;
import dk.aau.sw3.p32operate.dataAccess.entities.UserEntity;
import dk.aau.sw3.p32operate.dataAccess.repositories.IUsersRepository;
import dk.aau.sw3.p32operate.business.exceptions.InvalidNotificationException;
import dk.aau.sw3.p32operate.business.exceptions.NotificationNotFoundException;
import dk.aau.sw3.p32operate.business.exceptions.RoomNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
@Import({
        NotificationService.class,
        NotificationMapper.class,
        UserNotificationMapper.class
})
public class NotificationServiceIntegrationTests {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private IUsersRepository usersRepository;

    @Autowired
    private TestEntityManager entityManager;

    private UserEntity user1;
    private UserEntity user2;
    private UserEntity user3;

    @BeforeEach
    void setUp() {
        user1 = createUser(
                "User1",
                "user1@example.com",
                "11223344"
        );

        user2 = createUser(
                "User2",
                "user2@example.com",
                "44332211"
        );

        user3 = createUser(
                "User3",
                "user3@example.com",
                "87654321"
        );
    }

    private UserEntity createUser(
            String username,
            String email,
            String phoneNumber
    ) {
        UserEntity user = new UserEntity();

        user.setUsername(username);
        user.setPassword("test-password");
        user.setRole("ADMIN");
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);

        return usersRepository.save(user);
    }

    private Notification createNotification() {
        return new Notification(
                null,
                null,
                "Charge battery",
                "Electricity prices are currently low.",
                NotificationType.BATTERY_CHARGE_RECOMMENDED,
                null
        );
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void testSendNotificationToOneUser() {
        notificationService.sendToUser(
                createNotification(),
                user1.getId()
        );

        flushAndClear();

        List<UserNotification> notifications =
                notificationService.getNotifications(user1.getId());

        assertThat(notifications).hasSize(1);

        assertThat(notifications.getFirst()
                .getNotification().getTitle())
                .isEqualTo("Charge battery");

        assertThat(notificationService.getNotifications(user2.getId()))
                .isEmpty();

        assertThat(notificationService.getNotifications(user3.getId()))
                .isEmpty();
    }

    @Test
    void testSendNotificationToMultipleUsers() {
        notificationService.sendToUsers(
                createNotification(),
                List.of(user1.getId(), user2.getId())
        );

        flushAndClear();

        List<UserNotification> notifications1 =
                notificationService.getNotifications(user1.getId());

        List<UserNotification> notifications2 =
                notificationService.getNotifications(user2.getId());

        assertThat(notifications1).hasSize(1);
        assertThat(notifications2).hasSize(1);

        assertThat(notifications1.getFirst().getNotification().getId())
                .isEqualTo(
                        notifications2.getFirst().getNotification().getId()
                );

        assertThat(notificationService.getNotifications(user3.getId()))
                .isEmpty();
    }

    @Test
    void testSendNotificationToAllUsers() {
        notificationService.sendToAllUsers(createNotification());

        flushAndClear();

        assertThat(notificationService.getNotifications(user1.getId()))
                .hasSize(1);

        assertThat(notificationService.getNotifications(user2.getId()))
                .hasSize(1);

        assertThat(notificationService.getNotifications(user3.getId()))
                .hasSize(1);
    }

    @Test
    void testSendMultipleNotificationsToAllUsers() {
        Notification charge = createNotification();

        Notification discharge = new Notification(
                null,
                null,
                "Discharge battery",
                "Electricity prices are currently high.",
                NotificationType.BATTERY_DISCHARGE_RECOMMENDED,
                null
        );

        notificationService.sendToAllUsers(
                List.of(charge, discharge)
        );

        flushAndClear();

        assertThat(notificationService.getNotifications(user1.getId()))
                .hasSize(2);

        assertThat(notificationService.getNotifications(user2.getId()))
                .hasSize(2);

        assertThat(notificationService.getNotifications(user3.getId()))
                .hasSize(2);
    }

    @Test
    void testNewNotificationIsUnread() {
        notificationService.sendToUser(
                createNotification(),
                user1.getId()
        );

        flushAndClear();

        UserNotification notification =
                notificationService
                        .getNotifications(user1.getId())
                        .getFirst();

        assertThat(notification.isRead()).isFalse();
        assertThat(notification.getReadAt()).isNull();
    }

    @Test
    void testMarkNotificationAsRead() {
        notificationService.sendToUser(
                createNotification(),
                user1.getId()
        );

        flushAndClear();

        Integer notificationId =
                notificationService.getNotifications(user1.getId())
                        .getFirst()
                        .getNotification()
                        .getId();

        notificationService.markAsRead(
                user1.getId(),
                notificationId
        );

        flushAndClear();

        UserNotification notification =
                notificationService.getNotifications(user1.getId())
                        .getFirst();

        assertThat(notification.isRead()).isTrue();
        assertThat(notification.getReadAt()).isNotNull();
    }

    @Test
    void testReadStatusIsIndependentForEachUser() {
        notificationService.sendToAllUsers(createNotification());

        flushAndClear();

        Integer notificationId =
                notificationService.getNotifications(user1.getId())
                        .getFirst()
                        .getNotification()
                        .getId();

        notificationService.markAsRead(
                user1.getId(),
                notificationId
        );

        flushAndClear();

        assertThat(notificationService.getReadNotifications(user1.getId()))
                .hasSize(1);

        assertThat(notificationService.getUnreadNotifications(user1.getId()))
                .isEmpty();

        assertThat(notificationService.getReadNotifications(user2.getId()))
                .isEmpty();

        assertThat(notificationService.getUnreadNotifications(user2.getId()))
                .hasSize(1);

        assertThat(notificationService.getReadNotifications(user3.getId()))
                .isEmpty();

        assertThat(notificationService.getUnreadNotifications(user3.getId()))
                .hasSize(1);
    }

    @Test
    void testGetReadAndUnreadNotifications() {
        notificationService.sendToUser(
                createNotification(),
                user1.getId()
        );

        notificationService.sendToUser(
                createNotification(),
                user1.getId()
        );

        flushAndClear();

        Integer notificationId =
                notificationService.getNotifications(user1.getId())
                        .getFirst()
                        .getNotification()
                        .getId();

        notificationService.markAsRead(
                user1.getId(),
                notificationId
        );

        flushAndClear();

        assertThat(notificationService.getNotifications(user1.getId()))
                .hasSize(2);

        assertThat(notificationService.getReadNotifications(user1.getId()))
                .hasSize(1);

        assertThat(notificationService.getUnreadNotifications(user1.getId()))
                .hasSize(1);
    }

    @Test
    void testUnreadNotificationCount() {
        notificationService.sendToUser(
                createNotification(),
                user1.getId()
        );

        notificationService.sendToUser(
                createNotification(),
                user1.getId()
        );

        flushAndClear();

        assertThat(notificationService.getUnreadCount(user1.getId()))
                .isEqualTo(2);
    }

    @Test
    void testMarkAllNotificationsAsRead() {
        notificationService.sendToUser(
                createNotification(),
                user1.getId()
        );

        notificationService.sendToUser(
                createNotification(),
                user1.getId()
        );

        flushAndClear();

        notificationService.markAllAsRead(user1.getId());

        flushAndClear();

        assertThat(notificationService.getUnreadCount(user1.getId()))
                .isZero();

        assertThat(notificationService.getReadNotifications(user1.getId()))
                .hasSize(2);
    }

    @Test
    void testGetLatestThreeNotifications() {
        LocalDateTime createdAt =
                LocalDateTime.of(2026, 12, 15, 8, 0);

        for (int i = 1; i <= 5; i++) {
            Notification notification = new Notification(
                    null,
                    null,
                    "Notification " + i,
                    "Test notification",
                    NotificationType.BATTERY_CHARGE_RECOMMENDED,
                    createdAt.plusHours(i)
            );

            notificationService.sendToUser(
                    notification,
                    user1.getId()
            );
        }

        notificationService.sendToUser(
                createNotification(),
                user2.getId()
        );

        flushAndClear();

        List<UserNotification> notifications =
                notificationService.getLatestNotifications(user1.getId());

        assertThat(notifications).hasSize(3);

        assertThat(notifications.get(0).getNotification().getTitle())
                .isEqualTo("Notification 5");

        assertThat(notifications.get(1).getNotification().getTitle())
                .isEqualTo("Notification 4");

        assertThat(notifications.get(2).getNotification().getTitle())
                .isEqualTo("Notification 3");

        assertThat(notificationService.getNotifications(user1.getId()))
                .hasSize(5);

        assertThat(notificationService.getLatestNotifications(user2.getId()))
                .hasSize(1);
    }

    @Test
    void testGetLatestNotificationsWithFewerThanThreeNotifications() {
        notificationService.sendToUser(
                createNotification(),
                user1.getId()
        );

        notificationService.sendToUser(
                createNotification(),
                user1.getId()
        );

        flushAndClear();

        assertThat(notificationService.getLatestNotifications(user1.getId()))
                .hasSize(2);

        assertThat(notificationService.getLatestNotifications(user2.getId()))
                .isEmpty();
    }

    @Test
    void testDuplicateRecipientsReceiveOnlyOneNotification() {
        notificationService.sendToUsers(
                createNotification(),
                List.of(user1.getId(), user1.getId(), user2.getId())
        );

        flushAndClear();

        assertThat(notificationService.getNotifications(user1.getId()))
                .hasSize(1);

        assertThat(notificationService.getNotifications(user2.getId()))
                .hasSize(1);

        assertThat(notificationService.getNotifications(user3.getId()))
                .isEmpty();
    }

    @Test
    void testRejectNullNotification() {
        assertThatThrownBy(() ->
                notificationService.sendToUser(
                        null,
                        user1.getId()
                )
        ).isInstanceOf(InvalidNotificationException.class)
                .hasMessage("Notification is required");
    }

    @Test
    void testRejectEmptyRecipientList() {
        assertThatThrownBy(() ->
                notificationService.sendToUsers(
                        createNotification(),
                        List.of()
                )
        ).isInstanceOf(InvalidNotificationException.class);
    }

    @Test
    void testRejectNullRecipient() {
        assertThatThrownBy(() ->
                notificationService.sendToUsers(
                        createNotification(),
                        Arrays.asList(user1.getId(), null)
                )
        ).isInstanceOf(InvalidNotificationException.class);
    }

    @Test
    void testRejectNullUserId() {
        assertThatThrownBy(() ->
                notificationService.sendToUser(
                        createNotification(),
                        null
                )
        ).isInstanceOf(InvalidNotificationException.class)
                .hasMessage("User ID is required");
    }

    @Test
    void testRejectNonexistentRecipient() {
        assertThatThrownBy(() ->
                notificationService.sendToUsers(
                        createNotification(),
                        List.of(user1.getId(), -1L)
                )
        ).isInstanceOf(InvalidNotificationException.class)
                .hasMessage("One or more recipients do not exist");
    }

    @Test
    void testRejectNotificationWithExistingId() {
        Notification notification = new Notification(
                1,
                null,
                "Charge battery",
                "Electricity prices are currently low.",
                NotificationType.BATTERY_CHARGE_RECOMMENDED,
                null
        );

        assertThatThrownBy(() ->
                notificationService.sendToUser(
                        notification,
                        user1.getId()
                )
        ).isInstanceOf(InvalidNotificationException.class)
                .hasMessage("A new notification cannot already have an ID");
    }

    @Test
    void testRejectInvalidNotificationTitle() {
        Notification notification = new Notification(
                null,
                null,
                "",
                "Electricity prices are currently low.",
                NotificationType.BATTERY_CHARGE_RECOMMENDED,
                null
        );

        assertThatThrownBy(() ->
                notificationService.sendToUser(
                        notification,
                        user1.getId()
                )
        ).isInstanceOf(InvalidNotificationException.class)
                .hasMessage("Invalid notification title");
    }

    @Test
    void testRejectInvalidNotificationMessage() {
        Notification notification = new Notification(
                null,
                null,
                "Charge battery",
                "",
                NotificationType.BATTERY_CHARGE_RECOMMENDED,
                null
        );

        assertThatThrownBy(() ->
                notificationService.sendToUser(
                        notification,
                        user1.getId()
                )
        ).isInstanceOf(InvalidNotificationException.class)
                .hasMessage("Notification message is required");
    }

    @Test
    void testRejectMissingNotificationType() {
        Notification notification = new Notification(
                null,
                null,
                "Charge battery",
                "Electricity prices are currently low.",
                null,
                null
        );

        assertThatThrownBy(() ->
                notificationService.sendToUser(
                        notification,
                        user1.getId()
                )
        ).isInstanceOf(InvalidNotificationException.class)
                .hasMessage("Notification type is required");
    }

    @Test
    void testRejectNonexistentRoom() {
        Notification notification = new Notification(
                null,
                -1,
                "Temperature too high",
                "Room temperature is too high.",
                NotificationType.TEMPERATURE_TOO_HIGH,
                null
        );

        assertThatThrownBy(() ->
                notificationService.sendToUser(
                        notification,
                        user1.getId()
                )
        ).isInstanceOf(RoomNotFoundException.class)
                .hasMessage("Room not found");
    }

    @Test
    void testCannotMarkAnotherUsersNotificationAsRead() {
        notificationService.sendToUser(
                createNotification(),
                user1.getId()
        );

        flushAndClear();

        Integer notificationId =
                notificationService.getNotifications(user1.getId())
                        .getFirst()
                        .getNotification()
                        .getId();

        assertThatThrownBy(() ->
                notificationService.markAsRead(
                        user2.getId(),
                        notificationId
                )
        ).isInstanceOf(NotificationNotFoundException.class)
                .hasMessage("Notification not found");
    }
}
