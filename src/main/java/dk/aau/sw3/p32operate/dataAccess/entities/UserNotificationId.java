package dk.aau.sw3.p32operate.dataAccess.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Embeddable
@AllArgsConstructor
@NoArgsConstructor
@Getter
@EqualsAndHashCode
public class UserNotificationId implements Serializable {

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "notification_id")
    private Integer notificationId;
}