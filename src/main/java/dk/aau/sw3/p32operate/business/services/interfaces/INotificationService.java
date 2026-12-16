package dk.aau.sw3.p32operate.business.services.interfaces;

import dk.aau.sw3.p32operate.business.models.Notification;
import dk.aau.sw3.p32operate.business.models.UserNotification;

import java.util.List;

public interface INotificationService {

    void sendToUser(
            Notification notification,
            Long userId
    );

    void sendToUsers(
            Notification notification,
            List<Long> userIds
    );

    void sendToAllUsers(Notification notification);

    void sendToAllUsers(List<Notification> notifications);

    List<UserNotification> getNotifications(Long userId);

    List<UserNotification> getUnreadNotifications(Long userId);

    List<UserNotification> getReadNotifications(Long userId);

    long getUnreadCount(Long userId);

    void markAsRead(Long userId, Integer notificationId);

    void markAllAsRead(Long userId);

    List<UserNotification> getLatestNotifications(Long userId);
}
