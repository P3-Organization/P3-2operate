package dk.aau.sw3.p32operate.business.services;


import dk.aau.sw3.p32operate.business.mappers.interfaces.INotificationMapper;
import dk.aau.sw3.p32operate.business.mappers.interfaces.IUserNotificationMapper;
import dk.aau.sw3.p32operate.business.models.Notification;
import dk.aau.sw3.p32operate.business.models.UserNotification;
import dk.aau.sw3.p32operate.business.services.interfaces.INotificationService;

import dk.aau.sw3.p32operate.dataAccess.entities.NotificationEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.RoomEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.UserEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.UserNotificationEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.UserNotificationId;

import dk.aau.sw3.p32operate.business.exceptions.InvalidNotificationException;
import dk.aau.sw3.p32operate.business.exceptions.NotificationNotFoundException;
import dk.aau.sw3.p32operate.business.exceptions.RoomNotFoundException;

import dk.aau.sw3.p32operate.dataAccess.repositories.INotificationRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IUserNotificationRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IUsersRepository;
import dk.aau.sw3.p32operate.dataAccess.repositories.IRoomRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class NotificationService implements INotificationService {

    private final INotificationRepository notificationRepository;
    private final IUserNotificationRepository userNotificationRepository;
    private final IUsersRepository usersRepository;
    private final IRoomRepository roomRepository;

    private final INotificationMapper notificationMapper;
    private final IUserNotificationMapper userNotificationMapper;

    public NotificationService(
            INotificationRepository notificationRepository,
            IUserNotificationRepository userNotificationRepository,
            IUsersRepository usersRepository,
            IRoomRepository roomRepository,
            INotificationMapper notificationMapper,
            IUserNotificationMapper userNotificationMapper
    ) {
        this.notificationRepository = notificationRepository;
        this.userNotificationRepository = userNotificationRepository;
        this.usersRepository = usersRepository;
        this.roomRepository = roomRepository;
        this.notificationMapper = notificationMapper;
        this.userNotificationMapper = userNotificationMapper;
    }



    @Override
    public void sendToUser(
            Notification notification,
            Long userId
    ) {

        if (userId == null) {
            throw new InvalidNotificationException(
                    "User ID is required"
            );
        }

        sendToUsers(notification, List.of(userId));
    }



    @Override
    public void sendToUsers(
            Notification notification,
            List<Long> userIds
    ) {

        if (userIds == null || userIds.isEmpty()
                || userIds.stream().anyMatch(id -> id == null)) {

            throw new InvalidNotificationException(
                    "All recipient IDs must be non-null and at least one recipient is required"
            );
        }

        Set<Long> uniqueUserIds = new HashSet<>(userIds);

        List<UserEntity> users =
                usersRepository.findAllById(uniqueUserIds);

        if (users.size() != uniqueUserIds.size()) {

            throw new InvalidNotificationException(
                    "One or more recipients do not exist"
            );
        }

        createAndAssignNotification(notification, users);
    }



    @Override
    public void sendToAllUsers(Notification notification) {

        List<UserEntity> users = usersRepository.findAll();

        if (users.isEmpty()) {
            return;
        }

        createAndAssignNotification(notification, users);
    }

    @Override
    @Transactional
    public void sendToAllUsers(List<Notification> notifications) {

        for (Notification notification : notifications) {
            sendToAllUsers(notification);
        }
    }



    private void createAndAssignNotification(
            Notification notification,
            List<UserEntity> users
    ) {

        validateNotification(notification);

        RoomEntity roomEntity = null;

        if (notification.getRoomId() != null) {

            roomEntity = roomRepository
                    .findByRoomId(notification.getRoomId())
                    .orElseThrow(() ->
                            new RoomNotFoundException(
                                    "Room not found"
                            )
                    );
        }

        NotificationEntity notificationEntity =
                notificationMapper.mapFromNotificationToEntity(
                        notification,
                        roomEntity
                );

        NotificationEntity savedNotification =
                notificationRepository.save(notificationEntity);

        Notification savedModel =
                notificationMapper.mapFromEntityToNotification(
                        savedNotification
                );

        List<UserNotificationEntity> recipientEntities =
                new ArrayList<>();

        for (UserEntity user : users) {

            UserNotification userNotification =
                    new UserNotification(
                            user.getId(),
                            savedModel,
                            false,
                            null
                    );

            UserNotificationEntity recipientEntity =
                    userNotificationMapper.mapFromUserNotificationToEntity(
                            userNotification,
                            user,
                            savedNotification
                    );

            recipientEntities.add(recipientEntity);
        }

        userNotificationRepository.saveAll(recipientEntities);
    }



    private void validateNotification(Notification notification) {

        if (notification == null) {
            throw new InvalidNotificationException(
                    "Notification is required"
            );
        }

        if (notification.getId() != null) {
            throw new InvalidNotificationException(
                    "A new notification cannot already have an ID"
            );
        }

        if (notification.getTitle() == null
                || notification.getTitle().isBlank()
                || notification.getTitle().length() > 255) {

            throw new InvalidNotificationException(
                    "Invalid notification title"
            );
        }

        if (notification.getMessage() == null
                || notification.getMessage().isBlank()) {

            throw new InvalidNotificationException(
                    "Notification message is required"
            );
        }

        if (notification.getType() == null) {

            throw new InvalidNotificationException(
                    "Notification type is required"
            );
        }
    }



    @Override
    @Transactional(readOnly = true)
    public List<UserNotification> getNotifications(Long userId) {

        List<UserNotificationEntity> entities =
                userNotificationRepository
                        .findById_UserIdOrderByNotification_CreatedAtDesc(
                                userId
                        );

        return userNotificationMapper
                .mapFromMultipleEntitiesToUserNotifications(
                        entities
                );
    }



    @Override
    @Transactional(readOnly = true)
    public List<UserNotification> getUnreadNotifications(Long userId) {

        List<UserNotificationEntity> entities =
                userNotificationRepository
                        .findById_UserIdAndReadOrderByNotification_CreatedAtDesc(
                                userId,
                                false
                        );

        return userNotificationMapper
                .mapFromMultipleEntitiesToUserNotifications(
                        entities
                );
    }



    @Override
    @Transactional(readOnly = true)
    public List<UserNotification> getReadNotifications(Long userId) {

        List<UserNotificationEntity> entities =
                userNotificationRepository
                        .findById_UserIdAndReadOrderByNotification_CreatedAtDesc(
                                userId,
                                true
                        );

        return userNotificationMapper
                .mapFromMultipleEntitiesToUserNotifications(
                        entities
                );
    }



    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {

        return userNotificationRepository
                .countById_UserIdAndReadFalse(userId);
    }



    @Override
    public void markAsRead(
            Long userId,
            Integer notificationId
    ) {

        UserNotificationId id =
                new UserNotificationId(
                        userId,
                        notificationId
                );

        UserNotificationEntity entity =
                userNotificationRepository.findById(id)
                        .orElseThrow(() ->
                                new NotificationNotFoundException(
                                        "Notification not found"
                                )
                        );
        /* Changes are automatically persisted through Hibernate's
         dirty checking when the transaction is flushed. */

        entity.markAsRead();
    }



    @Override
    public void markAllAsRead(Long userId) {

        List<UserNotificationEntity> entities =
                userNotificationRepository
                        .findById_UserIdAndReadOrderByNotification_CreatedAtDesc(
                                userId,
                                false
                        );
        /* The retrieved entities are managed by Hibernate,
        so explicit save calls are not required. */

        for (UserNotificationEntity entity : entities) {
            entity.markAsRead();
        }
    }


    @Override
    @Transactional(readOnly = true)
    public List<UserNotification> getLatestNotifications(Long userId) {

        return userNotificationMapper
                .mapFromMultipleEntitiesToUserNotifications(
                        userNotificationRepository
                                .findTop3ById_UserIdOrderByNotification_CreatedAtDesc(
                                        userId
                                )
                );
    }

}