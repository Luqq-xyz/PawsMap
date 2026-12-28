-- PawsMap database schema
-- MySQL 8.x / MariaDB compatible
-- Core report table, matching the Laravel migrations.

CREATE DATABASE IF NOT EXISTS pawsmap_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE pawsmap_db;

CREATE TABLE IF NOT EXISTS animal_reports (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    username VARCHAR(255) NOT NULL,
    contact_number VARCHAR(30) NULL,
    category VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    latitude DECIMAL(10,7) NOT NULL,
    longitude DECIMAL(10,7) NOT NULL,
    location VARCHAR(255) NULL,
    device_info VARCHAR(255) NULL,
    created_at TIMESTAMP NULL,
    updated_at TIMESTAMP NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
