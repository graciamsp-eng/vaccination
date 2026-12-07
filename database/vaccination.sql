-- =====================================================================
-- Projet Spring Boot - Thème 8 : Suivi de la vaccination et carnet de santé
-- Script de création de la base + jeu de données de démonstration (MySQL 8)
-- ATTENTION : ce script SUPPRIME puis recrée les tables (usage développement).
-- Les comptes utilisateurs (agent, responsable, parent) sont créés par
-- l'application au premier démarrage, avec mot de passe chiffré BCrypt.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS vaccination_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vaccination_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS journal_action;
DROP TABLE IF EXISTS dose;
DROP TABLE IF EXISTS stock_vaccin;
DROP TABLE IF EXISTS calendrier_vaccinal;
DROP TABLE IF EXISTS utilisateur;
DROP TABLE IF EXISTS enfant;
DROP TABLE IF EXISTS parent;
DROP TABLE IF EXISTS centre_sante;
DROP TABLE IF EXISTS vaccin;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------- STRUCTURE ----------------------------
CREATE TABLE parent (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(80) NOT NULL,
    prenom VARCHAR(80) NOT NULL,
    telephone VARCHAR(20) NOT NULL,
    email VARCHAR(120),
    adresse VARCHAR(200)
) ENGINE=InnoDB;

CREATE TABLE enfant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(80) NOT NULL,
    prenom VARCHAR(80) NOT NULL,
    date_naissance DATE NOT NULL,
    sexe VARCHAR(10) NOT NULL,
    parent_id BIGINT NOT NULL,
    CONSTRAINT fk_enfant_parent FOREIGN KEY (parent_id) REFERENCES parent(id)
) ENGINE=InnoDB;

CREATE TABLE vaccin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE calendrier_vaccinal (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vaccin_id BIGINT NOT NULL,
    numero_dose INT NOT NULL,
    age_minimum_jours INT NOT NULL,
    age_recommande_jours INT NOT NULL,
    intervalle_min_jours INT NOT NULL,
    CONSTRAINT fk_cal_vaccin FOREIGN KEY (vaccin_id) REFERENCES vaccin(id),
    CONSTRAINT uk_cal_vaccin_dose UNIQUE (vaccin_id, numero_dose)
) ENGINE=InnoDB;

CREATE TABLE centre_sante (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(120) NOT NULL,
    ville VARCHAR(80) NOT NULL,
    adresse VARCHAR(200)
) ENGINE=InnoDB;

CREATE TABLE stock_vaccin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    centre_id BIGINT NOT NULL,
    vaccin_id BIGINT NOT NULL,
    quantite INT NOT NULL,
    seuil_alerte INT NOT NULL,
    CONSTRAINT fk_stock_centre FOREIGN KEY (centre_id) REFERENCES centre_sante(id),
    CONSTRAINT fk_stock_vaccin FOREIGN KEY (vaccin_id) REFERENCES vaccin(id),
    CONSTRAINT uk_stock_centre_vaccin UNIQUE (centre_id, vaccin_id)
) ENGINE=InnoDB;

CREATE TABLE dose (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    enfant_id BIGINT NOT NULL,
    vaccin_id BIGINT NOT NULL,
    numero_dose INT NOT NULL,
    date_administration DATE NOT NULL,
    numero_lot VARCHAR(50) NOT NULL,
    centre_id BIGINT NOT NULL,
    agent VARCHAR(80),
    CONSTRAINT fk_dose_enfant FOREIGN KEY (enfant_id) REFERENCES enfant(id),
    CONSTRAINT fk_dose_vaccin FOREIGN KEY (vaccin_id) REFERENCES vaccin(id),
    CONSTRAINT fk_dose_centre FOREIGN KEY (centre_id) REFERENCES centre_sante(id),
    CONSTRAINT uk_dose_unique UNIQUE (enfant_id, vaccin_id, numero_dose)
) ENGINE=InnoDB;

CREATE TABLE utilisateur (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nom_complet VARCHAR(120),
    role VARCHAR(30) NOT NULL,
    parent_id BIGINT NULL,
    CONSTRAINT fk_user_parent FOREIGN KEY (parent_id) REFERENCES parent(id)
) ENGINE=InnoDB;

CREATE TABLE journal_action (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    date_heure DATETIME NOT NULL,
    utilisateur VARCHAR(80) NOT NULL,
    action VARCHAR(60) NOT NULL,
    details VARCHAR(500)
) ENGINE=InnoDB;

-- ------------------------ DONNEES DE DEMONSTRATION ------------------------
INSERT INTO vaccin (id, nom, description) VALUES
 (1, 'BCG', 'Tuberculose'),
 (2, 'Hépatite B', 'Dose de naissance'),
 (3, 'VPO', 'Poliomyélite (vaccin oral)'),
 (4, 'Pentavalent', 'Diphtérie, tétanos, coqueluche, hépatite B, Hib'),
 (5, 'Pneumocoque', 'Infections à pneumocoque'),
 (6, 'Rotavirus', 'Diarrhées à rotavirus'),
 (7, 'Rougeole', 'Rougeole - rubéole'),
 (8, 'Fièvre jaune', 'Fièvre jaune');

-- Calendrier INDICATIF (jours) : à adapter au calendrier officiel du programme élargi de vaccination
INSERT INTO calendrier_vaccinal (vaccin_id, numero_dose, age_minimum_jours, age_recommande_jours, intervalle_min_jours) VALUES
 (1, 1,   0,   0,  0),
 (2, 1,   0,   0,  0),
 (3, 1,  42,  42,  0), (3, 2,  70,  70, 28), (3, 3,  98,  98, 28),
 (4, 1,  42,  42,  0), (4, 2,  70,  70, 28), (4, 3,  98,  98, 28),
 (5, 1,  42,  42,  0), (5, 2,  70,  70, 28), (5, 3,  98,  98, 28),
 (6, 1,  42,  42,  0), (6, 2,  70,  70, 28),
 (7, 1, 270, 270,  0), (7, 2, 450, 450, 28),
 (8, 1, 270, 270,  0);

INSERT INTO centre_sante (id, nom, ville, adresse) VALUES
 (1, 'Centre de santé Les Palmiers', 'Libreville', 'Quartier Les Palmiers'),
 (2, 'Centre de santé Bel-Air', 'Libreville', 'Avenue Bel-Air');

INSERT INTO stock_vaccin (centre_id, vaccin_id, quantite, seuil_alerte) VALUES
 (1, 1, 40, 10), (1, 2, 40, 10), (1, 3, 40, 10), (1, 4, 40, 10),
 (1, 5, 40, 10), (1, 6,  6, 10), (1, 7, 40, 10), (1, 8, 40, 10),
 (2, 1, 25, 10), (2, 3, 30, 10), (2, 4,  3, 10);

INSERT INTO parent (id, nom, prenom, telephone, email, adresse) VALUES
 (1, 'Mba Nguema', 'Aline',   '074 12 34 56', 'aline.mba@example.ga',    'Libreville'),
 (2, 'Obame',      'Jean',    '066 23 45 67', 'jean.obame@example.ga',   'Libreville'),
 (3, 'Nzamba',     'Chantal', '077 34 56 78', NULL,                      'Owendo');

-- Les dates de naissance sont relatives à la date du jour : les retards restent visibles à chaque démonstration
INSERT INTO enfant (id, nom, prenom, date_naissance, sexe, parent_id) VALUES
 (1, 'Mba Nguema', 'Léa',   DATE_SUB(CURDATE(), INTERVAL 130 DAY), 'F', 1),
 (2, 'Obame',      'Kevin', DATE_SUB(CURDATE(), INTERVAL 20 DAY),  'M', 2),
 (3, 'Nzamba',     'Grace', DATE_SUB(CURDATE(), INTERVAL 300 DAY), 'F', 3),
 (4, 'Mba Nguema', 'Paul',  DATE_SUB(CURDATE(), INTERVAL 550 DAY), 'M', 1);

INSERT INTO dose (enfant_id, vaccin_id, numero_dose, date_administration, numero_lot, centre_id, agent) VALUES
 -- Léa (130 jours) : BCG, Hépatite B, VPO 1, Pentavalent 1
 (1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 130 DAY), 'BCG-2026-A1', 1, 'agent'),
 (1, 2, 1, DATE_SUB(CURDATE(), INTERVAL 130 DAY), 'HEB-2026-B2', 1, 'agent'),
 (1, 3, 1, DATE_SUB(CURDATE(), INTERVAL 85 DAY),  'VPO-2026-C3', 1, 'agent'),
 (1, 4, 1, DATE_SUB(CURDATE(), INTERVAL 85 DAY),  'PEN-2026-D4', 1, 'agent'),
 -- Grace (300 jours) : plusieurs doses faites, d'autres en retard
 (3, 1, 1, DATE_SUB(CURDATE(), INTERVAL 300 DAY), 'BCG-2026-A1', 1, 'agent'),
 (3, 2, 1, DATE_SUB(CURDATE(), INTERVAL 300 DAY), 'HEB-2026-B2', 1, 'agent'),
 (3, 3, 1, DATE_SUB(CURDATE(), INTERVAL 255 DAY), 'VPO-2026-C3', 1, 'agent'),
 (3, 3, 2, DATE_SUB(CURDATE(), INTERVAL 225 DAY), 'VPO-2026-C3', 1, 'agent'),
 (3, 4, 1, DATE_SUB(CURDATE(), INTERVAL 255 DAY), 'PEN-2026-D4', 1, 'agent'),
 (3, 4, 2, DATE_SUB(CURDATE(), INTERVAL 225 DAY), 'PEN-2026-D4', 1, 'agent'),
 -- Paul (550 jours) : calendrier presque complet
 (4, 1, 1, DATE_SUB(CURDATE(), INTERVAL 550 DAY), 'BCG-2025-A0', 1, 'agent'),
 (4, 2, 1, DATE_SUB(CURDATE(), INTERVAL 550 DAY), 'HEB-2025-B0', 1, 'agent'),
 (4, 3, 1, DATE_SUB(CURDATE(), INTERVAL 505 DAY), 'VPO-2025-C0', 1, 'agent'),
 (4, 3, 2, DATE_SUB(CURDATE(), INTERVAL 475 DAY), 'VPO-2025-C0', 1, 'agent'),
 (4, 3, 3, DATE_SUB(CURDATE(), INTERVAL 445 DAY), 'VPO-2025-C0', 1, 'agent'),
 (4, 4, 1, DATE_SUB(CURDATE(), INTERVAL 505 DAY), 'PEN-2025-D0', 1, 'agent'),
 (4, 4, 2, DATE_SUB(CURDATE(), INTERVAL 475 DAY), 'PEN-2025-D0', 1, 'agent'),
 (4, 4, 3, DATE_SUB(CURDATE(), INTERVAL 445 DAY), 'PEN-2025-D0', 1, 'agent'),
 (4, 7, 1, DATE_SUB(CURDATE(), INTERVAL 270 DAY), 'ROU-2026-E1', 1, 'agent'),
 (4, 8, 1, DATE_SUB(CURDATE(), INTERVAL 270 DAY), 'FJA-2026-F1', 1, 'agent');
