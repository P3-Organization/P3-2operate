CREATE TABLE electricity_consumption (
    date TIMESTAMP PRIMARY KEY,
    kwh DOUBLE PRECISION NOT NULL,
    kr_total DOUBLE PRECISION NOT NULL,
    min_kr_total DOUBLE PRECISION NOT NULL
);

CREATE TABLE temp_room_recordings (
    time TIMESTAMP NOT NULL,
    humidity DOUBLE PRECISION NOT NULL,
    hoa_humidity DOUBLE PRECISION,
    temperature DOUBLE PRECISION,
    hoa_temperature DOUBLE PRECISION,
    signal_temperature TEXT
);

CREATE TABLE rooms(
    room_id INT PRIMARY KEY ,
    room_name VARCHAR(255) NOT NULL
);

CREATE TABLE room_recordings (
    id SERIAL PRIMARY KEY,
    room_id INT NOT NULL,
    time TIMESTAMP NOT NULL,
    humidity DOUBLE PRECISION NOT NULL,
    hoa_humidity DOUBLE PRECISION,
    temperature DOUBLE PRECISION NOT NULL ,
    hoa_temperature DOUBLE PRECISION,
    signal_temperature DOUBLE PRECISION,
    CONSTRAINT fk_room_id
        FOREIGN KEY (room_id)
        REFERENCES rooms(room_id)
        ON DELETE RESTRICT
);

CREATE TABLE actuators (
    id SERIAL PRIMARY KEY,
    type VARCHAR(20),
    state VARCHAR(20)
);

CREATE TABLE pumps (
    id INT PRIMARY KEY,
    room_id INT,
    CONSTRAINT fk_pump_to_actuator_id
                  FOREIGN KEY (id)
                  REFERENCES actuators(id)
                  ON DELETE RESTRICT,

    CONSTRAINT fk_pump_to_room_id
        FOREIGN KEY (room_id)
            REFERENCES rooms(room_id)
            ON DELETE RESTRICT
);

CREATE TABLE batteries (
    id INT PRIMARY KEY,
    capacity DOUBLE PRECISION,
    level DOUBLE PRECISION,
    CONSTRAINT fk_battery_to_actuator_id
        FOREIGN KEY (id)
        REFERENCES actuators(id)
        ON DELETE RESTRICT
);

CREATE TABLE state_records (
    id SERIAL PRIMARY KEY,
    actuator_id INT,
    previous_state VARCHAR(20),
    new_state VARCHAR(20),
    CONSTRAINT fk_state_record
        FOREIGN KEY (actuator_id)
        REFERENCES actuators(id)
        ON DELETE RESTRICT
)


