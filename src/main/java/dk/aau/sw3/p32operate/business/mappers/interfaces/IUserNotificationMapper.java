package dk.aau.sw3.p32operate.business.mappers.interfaces;

import dk.aau.sw3.p32operate.business.models.UserNotification;
import dk.aau.sw3.p32operate.dataAccess.entities.NotificationEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.UserEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.UserNotificationEntity;

import java.util.List;

public interface IUserNotificationMapper {

    UserNotification mapFromEntityToUserNotification(
            UserNotificationEntity entity
    );

    List<UserNotification> mapFromMultipleEntitiesToUserNotifications(
            List<UserNotificationEntity> entities
    );

    UserNotificationEntity mapFromUserNotificationToEntity(
            UserNotification userNotification,
            UserEntity userEntity,
            NotificationEntity notificationEntity
    );
}
