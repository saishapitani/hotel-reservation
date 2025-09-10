-- V1__schema.sql
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- app users
CREATE TABLE app_user (
  id          BIGSERIAL PRIMARY KEY,
  email       VARCHAR(255) NOT NULL UNIQUE,
  password    VARCHAR(255) NOT NULL,
  role        VARCHAR(30)  NOT NULL DEFAULT 'USER'
);

-- hotels
CREATE TABLE hotel (
  id       BIGSERIAL PRIMARY KEY,
  name     VARCHAR(200) NOT NULL,
  city     VARCHAR(120) NOT NULL,
  state    VARCHAR(10)  NOT NULL,
  zipcode  VARCHAR(15)  NOT NULL
);

-- room types (exactly 4 rows: Double Double, Queen, King, Suite)
CREATE TABLE room_type (
  id    BIGSERIAL PRIMARY KEY,
  code  VARCHAR(50)  NOT NULL UNIQUE,
  name  VARCHAR(100) NOT NULL UNIQUE
);

-- hotel_room: price + stock per (hotel, room_type)
CREATE TABLE hotel_room (
  id            BIGSERIAL PRIMARY KEY,
  hotel_id      BIGINT NOT NULL REFERENCES hotel(id) ON DELETE CASCADE,
  room_type_id  BIGINT NOT NULL REFERENCES room_type(id) ON DELETE RESTRICT,
  base_price    NUMERIC(10,2) NOT NULL,
  total_rooms   INT NOT NULL DEFAULT 10,
  UNIQUE (hotel_id, room_type_id)
);

-- reservations
CREATE TABLE reservation (
  id            BIGSERIAL PRIMARY KEY,
  user_id       BIGINT NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
  hotel_id      BIGINT NOT NULL REFERENCES hotel(id) ON DELETE CASCADE,
  room_type_id  BIGINT NOT NULL REFERENCES room_type(id) ON DELETE RESTRICT,
  status        VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE | CANCELED | COMPLETED
  check_in      DATE NOT NULL,
  check_out     DATE NOT NULL,
  no_of_guests  INT  NOT NULL DEFAULT 1,
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_hotel_zip ON hotel(zipcode);
CREATE INDEX idx_hr_hotel ON hotel_room(hotel_id);
CREATE INDEX idx_res_user ON reservation(user_id);
CREATE INDEX idx_res_user_status ON reservation(user_id, status);
