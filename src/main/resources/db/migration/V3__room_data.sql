/*
This file takes each csv into a temp file, then copies that into the actual room table.
This is because there are no IDs in the CSV, so wee need to insert a room ID for each csv.
We also convert the signal_temperature to a double, by recplacing , with .
After each table be Truncate to not insert the same data twice.

All of this is neccesarry so each CSV has a different room ID.

 */

 --Fjordstue
COPY temp_room_recordings (time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
    FROM '/csv/RoomCSV/Fjordstue.csv'
    WITH(FORMAT csv, HEADER true);

INSERT INTO rooms(room_id, room_name)
VALUES (1, 'Fjordstue');

INSERT INTO room_recordings(room_id, time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
SELECT 1, time, humidity, hoa_humidity, temperature, hoa_temperature, REPLACE("signal_temperature", ',', '.')::DOUBLE PRECISION
FROM temp_room_recordings;

WITH new_actuator AS (
    INSERT INTO actuators (state, type)
    VALUES ('IDLE', 'PUMP')
    RETURNING id
)
INSERT INTO pumps (id, room_id)
SELECT id, 1
FROM new_actuator;

TRUNCATE TABLE temp_room_recordings;

--Hall nord
COPY temp_room_recordings (time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
    FROM '/csv/RoomCSV/HallNord.csv'
    WITH(FORMAT csv, HEADER true);

INSERT INTO rooms(room_id, room_name)
VALUES (2,'Hall nord');

INSERT INTO room_recordings(room_id, time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
SELECT 2, time, humidity, hoa_humidity, temperature, hoa_temperature, REPLACE("signal_temperature", ',', '.')::DOUBLE PRECISION
FROM temp_room_recordings;


WITH new_actuator AS (
INSERT INTO actuators (state, type)
VALUES ('IDLE', 'PUMP')
    RETURNING id
    )
INSERT INTO pumps (id, room_id)
SELECT id, 2
FROM new_actuator;

TRUNCATE TABLE temp_room_recordings;

--Hall Syd
COPY temp_room_recordings (time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
    FROM '/csv/RoomCSV/HallSyd.csv'
    WITH(FORMAT csv, HEADER true);

INSERT INTO rooms(room_id, room_name)
VALUES (3,'Hall syd');

INSERT INTO room_recordings(room_id, time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
SELECT 3, time, humidity, hoa_humidity, temperature, hoa_temperature, REPLACE("signal_temperature", ',', '.')::DOUBLE PRECISION
FROM temp_room_recordings;


WITH new_actuator AS (
INSERT INTO actuators (state, type)
VALUES ('IDLE', 'PUMP')
    RETURNING id
    )
INSERT INTO pumps (id, room_id)
SELECT id, 3
FROM new_actuator;

TRUNCATE TABLE temp_room_recordings;

--Restaurant nord
COPY temp_room_recordings (time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
    FROM '/csv/RoomCSV/RestarantNord.csv'
    WITH(FORMAT csv, HEADER true);

INSERT INTO rooms(room_id, room_name)
VALUES (4,'Restaurant nord');

INSERT INTO room_recordings(room_id, time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
SELECT 4, time, humidity, hoa_humidity, temperature, hoa_temperature, REPLACE("signal_temperature", ',', '.')::DOUBLE PRECISION
FROM temp_room_recordings;


WITH new_actuator AS (
INSERT INTO actuators (state, type)
VALUES ('IDLE', 'PUMP')
    RETURNING id
    )
INSERT INTO pumps (id, room_id)
SELECT id, 4
FROM new_actuator;

TRUNCATE TABLE temp_room_recordings;

--Restaurant syd
COPY temp_room_recordings (time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
    FROM '/csv/RoomCSV/RestarantSyd.csv'
    WITH(FORMAT csv, HEADER true);

INSERT INTO rooms(room_id, room_name)
VALUES (5,'Restaurant syd');

INSERT INTO room_recordings(room_id, time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
SELECT 5, time, humidity, hoa_humidity, temperature, hoa_temperature, REPLACE("signal_temperature", ',', '.')::DOUBLE PRECISION
FROM temp_room_recordings;


WITH new_actuator AS (
INSERT INTO actuators (state, type)
VALUES ('IDLE', 'PUMP')
    RETURNING id
    )
INSERT INTO pumps (id, room_id)
SELECT id, 5
FROM new_actuator;

TRUNCATE TABLE temp_room_recordings;

--Room 49
COPY temp_room_recordings (time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
    FROM '/csv/RoomCSV/Room49.csv'
    WITH(FORMAT csv, HEADER true);

INSERT INTO rooms(room_id, room_name)
VALUES (6,'Room 49');

INSERT INTO room_recordings(room_id,time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
SELECT 6, time, humidity, hoa_humidity, temperature, hoa_temperature, REPLACE("signal_temperature", ',', '.')::DOUBLE PRECISION
FROM temp_room_recordings;


WITH new_actuator AS (
INSERT INTO actuators (state, type)
VALUES ('IDLE', 'PUMP')
    RETURNING id
    )
INSERT INTO pumps (id, room_id)
SELECT id, 6
FROM new_actuator;

TRUNCATE TABLE temp_room_recordings;

--Room 50
COPY temp_room_recordings (time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
    FROM '/csv/RoomCSV/Room50.csv'
    WITH(FORMAT csv, HEADER true);

INSERT INTO rooms(room_id, room_name)
VALUES (7,'Room 50');

INSERT INTO room_recordings(room_id,time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
SELECT 7,  time, humidity, hoa_humidity, temperature, hoa_temperature, REPLACE("signal_temperature", ',', '.')::DOUBLE PRECISION
FROM temp_room_recordings;


WITH new_actuator AS (
INSERT INTO actuators (state, type)
VALUES ('IDLE', 'PUMP')
    RETURNING id
    )
INSERT INTO pumps (id, room_id)
SELECT id, 7
FROM new_actuator;

TRUNCATE TABLE temp_room_recordings;

--Room 61
COPY temp_room_recordings (time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
    FROM '/csv/RoomCSV/Room61.csv'
    WITH(FORMAT csv, HEADER true);

INSERT INTO rooms(room_id, room_name)
VALUES (8,'Room 61');

INSERT INTO room_recordings(room_id,time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
SELECT 8, time, humidity, hoa_humidity, temperature, hoa_temperature, REPLACE("signal_temperature", ',', '.')::DOUBLE PRECISION
FROM temp_room_recordings;


WITH new_actuator AS (
INSERT INTO actuators (state, type)
VALUES ('IDLE', 'PUMP')
    RETURNING id
    )
INSERT INTO pumps (id, room_id)
SELECT id, 8
FROM new_actuator;

TRUNCATE TABLE temp_room_recordings;

--Room 62
COPY temp_room_recordings (time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
    FROM '/csv/RoomCSV/Room62.csv'
    WITH(FORMAT csv, HEADER true);

INSERT INTO rooms(room_id, room_name)
VALUES (9,'Room 62');

INSERT INTO room_recordings(room_id,time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
SELECT 9, time, humidity, hoa_humidity, temperature, hoa_temperature, REPLACE("signal_temperature", ',', '.')::DOUBLE PRECISION
FROM temp_room_recordings;


WITH new_actuator AS (
INSERT INTO actuators (state, type)
VALUES ('IDLE', 'PUMP')
    RETURNING id
    )
INSERT INTO pumps (id, room_id)
SELECT id, 9
FROM new_actuator;

TRUNCATE TABLE temp_room_recordings;

--Room 63
COPY temp_room_recordings (time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
    FROM '/csv/RoomCSV/Room63.csv'
    WITH(FORMAT csv, HEADER true);

INSERT INTO rooms(room_id, room_name)
VALUES (10,'Room 63');

INSERT INTO room_recordings(room_id,time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
SELECT 10,time, humidity, hoa_humidity, temperature, hoa_temperature, REPLACE("signal_temperature", ',', '.')::DOUBLE PRECISION
FROM temp_room_recordings;


WITH new_actuator AS (
INSERT INTO actuators (state, type)
VALUES ('IDLE', 'PUMP')
    RETURNING id
    )
INSERT INTO pumps (id, room_id)
SELECT id, 10
FROM new_actuator;

TRUNCATE TABLE temp_room_recordings;

--Room 64
COPY temp_room_recordings (time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
    FROM '/csv/RoomCSV/Room64.csv'
    WITH(FORMAT csv, HEADER true);

INSERT INTO rooms(room_id, room_name)
VALUES (11,'Room 64');

INSERT INTO room_recordings(room_id,time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
SELECT 11, time, humidity, hoa_humidity, temperature, hoa_temperature, REPLACE("signal_temperature", ',', '.')::DOUBLE PRECISION
FROM temp_room_recordings;


WITH new_actuator AS (
INSERT INTO actuators (state, type)
VALUES ('IDLE', 'PUMP')
    RETURNING id
    )
INSERT INTO pumps (id, room_id)
SELECT id, 11
FROM new_actuator;

TRUNCATE TABLE temp_room_recordings;

--StortKøkken
COPY temp_room_recordings (time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
    FROM '/csv/RoomCSV/StortKøkken.csv'
    WITH(FORMAT csv, HEADER true);

INSERT INTO rooms(room_id, room_name)
VALUES (12,'Stort køkken');

INSERT INTO room_recordings(room_id,time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
SELECT 12,time, humidity, hoa_humidity, temperature, hoa_temperature, REPLACE("signal_temperature", ',', '.')::DOUBLE PRECISION
FROM temp_room_recordings;


WITH new_actuator AS (
INSERT INTO actuators (state, type)
VALUES ('IDLE', 'PUMP')
    RETURNING id
    )
INSERT INTO pumps (id, room_id)
SELECT id, 12
FROM new_actuator;

TRUNCATE TABLE temp_room_recordings;

--Sydfløj
COPY temp_room_recordings (time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
    FROM '/csv/RoomCSV/Sydfløj.csv'
    WITH(FORMAT csv, HEADER true);

INSERT INTO rooms(room_id, room_name)
VALUES (13,'Sydfløj');

INSERT INTO room_recordings(room_id,time, humidity, hoa_humidity, temperature, hoa_temperature, signal_temperature)
SELECT 13, time, humidity, hoa_humidity, temperature, hoa_temperature, REPLACE("signal_temperature", ',', '.')::DOUBLE PRECISION
FROM temp_room_recordings;


WITH new_actuator AS (
INSERT INTO actuators (state, type)
VALUES ('IDLE', 'PUMP')
    RETURNING id
    )
INSERT INTO pumps (id, room_id)
SELECT id, 13
FROM new_actuator;

TRUNCATE TABLE temp_room_recordings;
