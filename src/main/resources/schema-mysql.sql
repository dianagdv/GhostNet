
CREATE DATABASE IF NOT EXISTS ghostnet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'ghostnet'@'localhost' IDENTIFIED BY 'ghostnet';
GRANT ALL PRIVILEGES ON ghostnet.* TO 'ghostnet'@'localhost';
FLUSH PRIVILEGES;

USE ghostnet;

CREATE TABLE IF NOT EXISTS person (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    typ            VARCHAR(20)  NOT NULL,
    name           VARCHAR(100) NOT NULL,
    telefonnummer  VARCHAR(30)  NOT NULL,
    benutzername   VARCHAR(50)  UNIQUE,      -- nur bei bergenden Personen
    passwort_hash  VARCHAR(255)              -- nur bei bergenden Personen
);

CREATE TABLE IF NOT EXISTS geisternetz (
    id                          BIGINT AUTO_INCREMENT PRIMARY KEY,
    breitengrad                 DOUBLE      NOT NULL,
    laengengrad                 DOUBLE      NOT NULL,
    groesse_qm                  DOUBLE      NOT NULL,
    status                      VARCHAR(30) NOT NULL,
    gemeldet_am                 DATETIME(6) NOT NULL,
    gemeldet_von_id             BIGINT NULL,          -- NULL = anonym gemeldet
    bergende_person_id          BIGINT NULL,          -- hoechstens eine bergende Person
    verschollen_gemeldet_von_id BIGINT NULL,
    version                     BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_netz_melder      FOREIGN KEY (gemeldet_von_id)             REFERENCES person (id),
    CONSTRAINT fk_netz_bergende    FOREIGN KEY (bergende_person_id)          REFERENCES person (id),
    CONSTRAINT fk_netz_verschollen FOREIGN KEY (verschollen_gemeldet_von_id) REFERENCES person (id)
);
