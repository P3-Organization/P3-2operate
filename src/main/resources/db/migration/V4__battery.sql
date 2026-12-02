WITH new_actuator AS (
INSERT INTO actuators (state, type)
VALUES ('IDLE', 'BATTERY')
    RETURNING id
    )
INSERT INTO batteries (id, capacity)
SELECT id, 178.24
FROM new_actuator;