CREATE DATABASE IF NOT EXISTS tripmate_ai CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE tripmate_ai;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER' CHECK (role IN ('ROLE_ADMIN', 'ROLE_USER')),
    account_status BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS destinations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    region VARCHAR(100) NOT NULL,
    country VARCHAR(80) NOT NULL DEFAULT 'India',
    category VARCHAR(40) NOT NULL,
    description VARCHAR(1200) NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    best_time VARCHAR(100) NOT NULL,
    estimated_cost INT NOT NULL CHECK (estimated_cost >= 0),
    rating DECIMAL(2,1) NOT NULL CHECK (rating BETWEEN 0 AND 5),
    hidden_gem BOOLEAN NOT NULL DEFAULT FALSE,
    attractions VARCHAR(800) NOT NULL
);

CREATE TABLE IF NOT EXISTS trips (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    destination VARCHAR(120) NOT NULL,
    duration_days INT NOT NULL CHECK (duration_days BETWEEN 1 AND 30),
    travelers INT NOT NULL CHECK (travelers BETWEEN 1 AND 20),
    budget DECIMAL(12,2) NOT NULL CHECK (budget >= 0),
    estimated_cost DECIMAL(12,2) NOT NULL CHECK (estimated_cost >= 0),
    start_date DATE NULL,
    share_code VARCHAR(40) NOT NULL UNIQUE,
    itinerary_json JSON NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_trip_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS attractions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    destination_id BIGINT NOT NULL,
    name VARCHAR(160) NOT NULL,
    description VARCHAR(1200) NOT NULL,
    distance_km DECIMAL(7,2) NULL CHECK (distance_km >= 0),
    entry_fee DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (entry_fee >= 0),
    visiting_minutes INT NULL CHECK (visiting_minutes > 0),
    latitude DECIMAL(10,7) NULL,
    longitude DECIMAL(10,7) NULL,
    image_url VARCHAR(500) NULL,
    CONSTRAINT fk_attraction_destination FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS itineraries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trip_id BIGINT NOT NULL UNIQUE,
    title VARCHAR(180) NOT NULL,
    preferences VARCHAR(500) NULL,
    generated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_itinerary_trip FOREIGN KEY (trip_id) REFERENCES trips(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS itinerary_activities (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    itinerary_id BIGINT NOT NULL,
    day_number INT NOT NULL CHECK (day_number > 0),
    time_of_day VARCHAR(20) NOT NULL CHECK (time_of_day IN ('MORNING', 'AFTERNOON', 'EVENING')),
    title VARCHAR(200) NOT NULL,
    description VARCHAR(1200) NULL,
    start_time TIME NULL,
    estimated_minutes INT NULL CHECK (estimated_minutes > 0),
    estimated_cost DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (estimated_cost >= 0),
    CONSTRAINT fk_activity_itinerary FOREIGN KEY (itinerary_id) REFERENCES itineraries(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS expenses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    trip_id BIGINT NOT NULL,
    category VARCHAR(40) NOT NULL,
    amount DECIMAL(12,2) NOT NULL CHECK (amount >= 0),
    note VARCHAR(500) NULL,
    CONSTRAINT fk_expense_trip FOREIGN KEY (trip_id) REFERENCES trips(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS saved_destinations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    destination_id BIGINT NOT NULL,
    saved_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_saved_user_destination UNIQUE (user_id, destination_id),
    CONSTRAINT fk_saved_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_saved_destination FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS reviews (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    destination_id BIGINT NOT NULL,
    rating TINYINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment VARCHAR(1200) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_review_user_destination UNIQUE (user_id, destination_id),
    CONSTRAINT fk_review_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_review_destination FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS chat_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NULL,
    session_key VARCHAR(80) NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('USER', 'ASSISTANT')),
    message VARCHAR(2000) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_chat_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_destination_region_category ON destinations(region, category);
CREATE INDEX idx_trip_user_start_date ON trips(user_id, start_date);
CREATE INDEX idx_attraction_destination ON attractions(destination_id);
CREATE INDEX idx_activity_itinerary_day ON itinerary_activities(itinerary_id, day_number);
