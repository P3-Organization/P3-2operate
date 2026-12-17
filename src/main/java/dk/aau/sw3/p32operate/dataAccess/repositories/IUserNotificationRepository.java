package dk.aau.sw3.p32operate.dataAccess.repositories;

import dk.aau.sw3.p32operate.dataAccess.entities.UserNotificationEntity;
import dk.aau.sw3.p32operate.dataAccess.entities.UserNotificationId;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface IUserNotificationRepository extends Repository<UserNotificationEntity, UserNotificationId> {

    Optional<UserNotificationEntity> findById(UserNotificationId id);

    List<UserNotificationEntity> findById_UserIdOrderByNotification_CreatedAtDesc(Long userId);

    List<UserNotificationEntity> findById_UserIdAndReadOrderByNotification_CreatedAtDesc(
            Long userId,
            boolean read
    );

    long countById_UserIdAndReadFalse(Long userId);

    UserNotificationEntity save(UserNotificationEntity userNotification);

    List<UserNotificationEntity> saveAll(Iterable<UserNotificationEntity> userNotifications);


    List<UserNotificationEntity>
    findTop3ById_UserIdOrderByNotification_CreatedAtDesc(Long userId);


}