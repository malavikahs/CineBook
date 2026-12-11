-- CineBook database schema (MySQL 8).
-- OPTIONAL: the backend creates these tables automatically (spring.jpa.hibernate.ddl-auto=update).
-- Use this file to understand the design, or to create the tables yourself in MySQL Workbench.

CREATE DATABASE IF NOT EXISTS cinebook CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinebook;

CREATE TABLE IF NOT EXISTS roles (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS users (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    name             VARCHAR(100) NOT NULL,
    email            VARCHAR(150) NOT NULL UNIQUE,
    password         VARCHAR(255) NOT NULL,
    phone            VARCHAR(20),
    preferred_genres VARCHAR(300),
    role_id          BIGINT NOT NULL,
    created_at       DATETIME(6),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE IF NOT EXISTS movies (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(200) NOT NULL,
    description   VARCHAR(2000),
    genre         VARCHAR(150) NOT NULL,
    language      VARCHAR(50)  NOT NULL,
    duration_mins INT NOT NULL,
    rating        DOUBLE NOT NULL DEFAULT 0,
    poster_url    VARCHAR(500),
    banner_url    VARCHAR(500),
    trailer_url   VARCHAR(500),
    release_date  DATE,
    cast_members  VARCHAR(500),
    director      VARCHAR(100),
    status        VARCHAR(20) NOT NULL,
    created_at    DATETIME(6),
    INDEX idx_movie_title (title),
    INDEX idx_movie_language (language),
    INDEX idx_movie_status (status)
);

CREATE TABLE IF NOT EXISTS theatres (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(150) NOT NULL,
    city    VARCHAR(80)  NOT NULL,
    address VARCHAR(300),
    INDEX idx_theatre_city (city)
);

CREATE TABLE IF NOT EXISTS screens (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50) NOT NULL,
    theatre_id  BIGINT NOT NULL,
    total_seats INT NOT NULL,
    rows_count  INT NOT NULL,
    cols_count  INT NOT NULL,
    CONSTRAINT fk_screen_theatre FOREIGN KEY (theatre_id) REFERENCES theatres(id)
);

CREATE TABLE IF NOT EXISTS seats (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    screen_id   BIGINT NOT NULL,
    row_label   VARCHAR(2) NOT NULL,
    seat_number INT NOT NULL,
    type        VARCHAR(20) NOT NULL,           -- REGULAR / PREMIUM / VIP
    CONSTRAINT fk_seat_screen FOREIGN KEY (screen_id) REFERENCES screens(id),
    CONSTRAINT uq_seat UNIQUE (screen_id, row_label, seat_number)
);

CREATE TABLE IF NOT EXISTS shows (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id  BIGINT NOT NULL,
    screen_id BIGINT NOT NULL,
    show_time DATETIME(6) NOT NULL,
    price     DOUBLE NOT NULL,
    CONSTRAINT fk_show_movie  FOREIGN KEY (movie_id)  REFERENCES movies(id),
    CONSTRAINT fk_show_screen FOREIGN KEY (screen_id) REFERENCES screens(id),
    INDEX idx_show_time (show_time),
    INDEX idx_show_movie (movie_id)
);

CREATE TABLE IF NOT EXISTS bookings (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_ref  VARCHAR(20) NOT NULL UNIQUE,
    user_id      BIGINT NOT NULL,
    show_id      BIGINT NOT NULL,
    seat_labels  VARCHAR(200),
    total_amount DOUBLE NOT NULL,
    discount     DOUBLE NOT NULL DEFAULT 0,
    coupon_code  VARCHAR(30),
    status       VARCHAR(20) NOT NULL,           -- PENDING / CONFIRMED / CANCELLED / EXPIRED
    created_at   DATETIME(6),
    CONSTRAINT fk_booking_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_booking_show FOREIGN KEY (show_id) REFERENCES shows(id),
    INDEX idx_booking_user (user_id),
    INDEX idx_booking_status (status)
);

-- The UNIQUE (show_id, seat_id) rule makes double-booking impossible, even with two users clicking at once.
CREATE TABLE IF NOT EXISTS booking_seats (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    seat_id    BIGINT NOT NULL,
    show_id    BIGINT NOT NULL,
    CONSTRAINT fk_bs_booking FOREIGN KEY (booking_id) REFERENCES bookings(id),
    CONSTRAINT fk_bs_seat    FOREIGN KEY (seat_id)    REFERENCES seats(id),
    CONSTRAINT fk_bs_show    FOREIGN KEY (show_id)    REFERENCES shows(id),
    CONSTRAINT uq_show_seat UNIQUE (show_id, seat_id)
);

CREATE TABLE IF NOT EXISTS payments (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id     BIGINT NOT NULL UNIQUE,
    amount         DOUBLE NOT NULL,
    method         VARCHAR(20),                  -- UPI / CARD / MOCK
    status         VARCHAR(20),                  -- SUCCESS / REFUNDED
    transaction_id VARCHAR(50),
    paid_at        DATETIME(6),
    CONSTRAINT fk_payment_booking FOREIGN KEY (booking_id) REFERENCES bookings(id)
);

CREATE TABLE IF NOT EXISTS reviews (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT NOT NULL,
    movie_id   BIGINT NOT NULL,
    rating     INT NOT NULL,
    comment    VARCHAR(1000),
    created_at DATETIME(6),
    CONSTRAINT fk_review_user  FOREIGN KEY (user_id)  REFERENCES users(id),
    CONSTRAINT fk_review_movie FOREIGN KEY (movie_id) REFERENCES movies(id),
    CONSTRAINT uq_review UNIQUE (user_id, movie_id)
);

CREATE TABLE IF NOT EXISTS wishlists (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id  BIGINT NOT NULL,
    movie_id BIGINT NOT NULL,
    CONSTRAINT fk_wish_user  FOREIGN KEY (user_id)  REFERENCES users(id),
    CONSTRAINT fk_wish_movie FOREIGN KEY (movie_id) REFERENCES movies(id),
    CONSTRAINT uq_wish UNIQUE (user_id, movie_id)
);

CREATE TABLE IF NOT EXISTS coupons (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    code             VARCHAR(30) NOT NULL UNIQUE,
    description      VARCHAR(200),
    discount_percent INT NOT NULL,
    max_discount     DOUBLE NOT NULL DEFAULT 0,
    min_amount       DOUBLE NOT NULL DEFAULT 0,
    valid_till       DATE,
    active           BIT(1) NOT NULL DEFAULT b'1'
);

CREATE TABLE IF NOT EXISTS notifications (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT NOT NULL,
    message    VARCHAR(500) NOT NULL,
    seen       BIT(1) NOT NULL DEFAULT b'0',
    created_at DATETIME(6),
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_notif_user (user_id)
);
