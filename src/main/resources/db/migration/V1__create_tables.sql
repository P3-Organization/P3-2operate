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

CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    username varchar(255) NOT NULL,
    password varchar(255) NOT NULL,
    email varchar(255) NOT NULL,
    phone_number varchar(255) NOT NULL,
    role varchar(255) NOT NULL
);

