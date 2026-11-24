WITH new_actuator AS (
INSERT INTO actuators (state, type)
VALUES ('IDLE', 'BATTERY')
    RETURNING id
    )
INSERT INTO batteries (id, capacity, level)
SELECT id, 178.24, 0
FROM new_actuator;