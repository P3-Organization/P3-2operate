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
    id SERIAL PRIMARY KEY NOT NULL,
    type VARCHAR(20) NOT NULL,
    state VARCHAR(20) NOT NULL
);

CREATE TABLE pumps (
    id INT PRIMARY KEY NOT NULL,
    room_id INT NOT NULL UNIQUE,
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
    id INT PRIMARY KEY NOT NULL,
    capacity DOUBLE PRECISION NOT NULL,
    CONSTRAINT fk_battery_to_actuator_id
        FOREIGN KEY (id)
        REFERENCES actuators(id)
        ON DELETE RESTRICT
);

CREATE TABLE state_records (
    id SERIAL PRIMARY KEY NOT NULL,
    actuator_id INT NOT NULL,
    previous_state VARCHAR(20) NOT NULL,
    new_state VARCHAR(20) NOT NULL,
    time TIMESTAMP NOT NULL,
    CONSTRAINT fk_state_record
        FOREIGN KEY (actuator_id)
        REFERENCES actuators(id)
        ON DELETE RESTRICT
);

CREATE TABLE battery_records (
    id SERIAL PRIMARY KEY NOT NULL,
    time TIMESTAMP NOT NULL,
    level DOUBLE PRECISION NOT NULL,
    battery_id INT NOT NULL,
    CONSTRAINT fk_battery_id
        FOREIGN KEY (battery_id)
        REFERENCES batteries(id)
        ON DELETE RESTRICT
);

CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    username varchar(255) NOT NULL,
    password varchar(255) NOT NULL,
    email varchar(255) NOT NULL,
    phone_number varchar(255) NOT NULL,
    role varchar(255) NOT NULL
);

