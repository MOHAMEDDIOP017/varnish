-- Script SQL pour créer la base de données et insérer des données de test
-- À exécuter dans phpMyAdmin ou MySQL Workbench

-- Créer la base de données
CREATE DATABASE IF NOT EXISTS student_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE student_db;

-- Créer la table etudiants (si elle n'existe pas déjà)
CREATE TABLE IF NOT EXISTS etudiants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe_hache VARCHAR(255) NOT NULL,
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insérer 1000 étudiants de test
DELIMITER $$

DROP PROCEDURE IF EXISTS InsertStudents$$

CREATE PROCEDURE InsertStudents()
BEGIN
    DECLARE i INT DEFAULT 1;
    
    -- Vider la table si elle contient déjà des données
    TRUNCATE TABLE etudiants;
    
    WHILE i <= 1000 DO
        INSERT INTO etudiants (nom, prenom, email, mot_de_passe_hache)
        VALUES (
            CONCAT('Nom', i),
            CONCAT('Prenom', i),
            CONCAT('etudiant', i, '@univ.fr'),
            CONCAT('HASHED_PASSWORD_', i)
        );
        SET i = i + 1;
    END WHILE;
END$$

DELIMITER ;

-- Exécuter la procédure pour insérer les données
CALL InsertStudents();

-- Supprimer la procédure après utilisation
DROP PROCEDURE IF EXISTS InsertStudents;

-- Vérifier les données insérées
SELECT COUNT(*) as total_etudiants FROM etudiants;
SELECT * FROM etudiants LIMIT 10;
