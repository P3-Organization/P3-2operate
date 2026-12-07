package dk.aau.sw3.p32operate.business.mappers;

import dk.aau.sw3.p32operate.business.mappers.interfaces.INotificationMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IUserNotificationMapper;
import dk.aau.sw3.p32operate.business.models.Notification;
import dk.aau.sw3.p32operate.business.models.UserNotification;
import dk.aau.sw3.p32operate.dataAccess.entities.NotificationEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.UserEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.UserNotificationEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.UserNotificationId;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class UserNotificationMapper
        implements IUserNotificationMapper {

    private final INotificationMapper notificationMapper;

    public UserNotificationMapper(
            INotificationMapper notificationMapper
    ) {
        this.notificationMapper = notificationMapper;
    }

    @Override
    public UserNotification mapFromEntityToUserNotification(
            UserNotificationEntity entity
    ) {

        Notification notification =
                notificationMapper.mapFromEntityToNotification(
                        entity.getNotification()
                );

        return new UserNotification(
                entity.getId().getUserId(),
                notification,
                entity.isRead(),
                entity.getReadAt()
        );
    }

    @Override
    public List<UserNotification>
    mapFromMultipleEntitiesToUserNotifications(
            List<UserNotificationEntity> entities
    ) {

        List<UserNotification> userNotifications =
                new ArrayList<>();

        if (entities == null) {
            return userNotifications;
        }

        for (UserNotificationEntity entity : entities) {
            userNotifications.add(
                    mapFromEntityToUserNotification(entity)
            );
        }

        return userNotifications;
    }

    @Override
    public UserNotificationEntity mapFromUserNotificationToEntity(
            UserNotification userNotification,
            UserEntity userEntity,
            NotificationEntity notificationEntity
    ) {

        UserNotificationId id = new UserNotificationId(
                userEntity.getId(),
                notificationEntity.getId()
        );

        return new UserNotificationEntity(
                id,
                userEntity,
                notificationEntity,
                userNotification.isRead(),
                userNotification.getReadAt()
        );
    }
}