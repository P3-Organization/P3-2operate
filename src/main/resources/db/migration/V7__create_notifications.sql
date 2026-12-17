CREATE TABLE notifications (
    notification_id SERIAL PRIMARY KEY,
    room_id INT,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT LOCALTIMESTAMP,

    FOREIGN KEY (room_id)
        REFERENCES rooms(room_id)
        ON DELETE SET NULL
);

CREATE TABLE user_notifications(
    user_id INT NOT NULL,
    notification_id INT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at TIMESTAMP,

    PRIMARY KEY (user_id, notification_id),

    FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE,

    FOREIGN KEY (notification_id)
        REFERENCES notifications(notification_id)
        ON DELETE CASCADE,

    CHECK (
        (is_read = FALSE AND read_at IS NULL)
        OR
        (is_read = TRUE AND read_at IS NOT NULL)
    )
);