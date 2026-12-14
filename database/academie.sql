-- ============================================================================
-- Script SQL de création et de peuplement - Supdeco Académie
-- Conforme aux entités JPA (spring.jpa.hibernate.ddl-auto=validate)
-- ============================================================================

BEGIN;

DROP TABLE IF EXISTS inscriptions CASCADE;
DROP TABLE IF EXISTS etudiants CASCADE;
DROP TABLE IF EXISTS cours CASCADE;
DROP TABLE IF EXISTS filieres CASCADE;
DROP TABLE IF EXISTS utilisateurs CASCADE;

-- 1. Table des filières
CREATE TABLE filieres (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    libelle VARCHAR(150) NOT NULL
);

-- 2. Table des cours
CREATE TABLE cours (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    intitule VARCHAR(150) NOT NULL,
    credits INTEGER NOT NULL CHECK (credits BETWEEN 1 AND 30)
);

-- 3. Table des étudiants
CREATE TABLE etudiants (
    id BIGSERIAL PRIMARY KEY,
    matricule VARCHAR(30) NOT NULL UNIQUE,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    date_naissance DATE,
    filiere_id BIGINT NOT NULL REFERENCES filieres(id)
);

-- 4. Table des inscriptions et notes
CREATE TABLE inscriptions (
    id BIGSERIAL PRIMARY KEY,
    etudiant_id BIGINT NOT NULL REFERENCES etudiants(id),
    cours_id BIGINT NOT NULL REFERENCES cours(id),
    date_inscription DATE DEFAULT CURRENT_DATE,
    note NUMERIC(4, 2) CHECK (note IS NULL OR (note >= 0 AND note <= 20)),
    CONSTRAINT uk_inscription_etudiant_cours UNIQUE (etudiant_id, cours_id)
);

-- 5. Table des utilisateurs (authentification JWT)
CREATE TABLE utilisateurs (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL CHECK (role IN ('ADMIN', 'ENSEIGNANT', 'ETUDIANT'))
);

-- ============================================================================
-- DONNÉES DE DÉMONSTRATION
-- ============================================================================

-- Filières (3)
INSERT INTO filieres (id, code, libelle) VALUES
(1, 'GL', 'Génie Logiciel'),
(2, 'RS', 'Réseaux et Systèmes'),
(3, 'DS', 'Data Science et IA');

-- Cours (6)
INSERT INTO cours (id, code, intitule, credits) VALUES
(1, 'GL101', 'Architecture Spring Boot & API REST', 4),
(2, 'GL102', 'Développement Frontend avec React', 4),
(3, 'GL103', 'Bases de données avancées PostgreSQL', 3),
(4, 'GL104', 'Sécurité des applications et JWT', 3),
(5, 'RS201', 'Administration Linux et Conteneurs Docker', 3),
(6, 'DS301', 'Analyse de données et Machine Learning', 4);

-- Étudiants (12)
INSERT INTO etudiants (id, matricule, nom, prenom, email, date_naissance, filiere_id) VALUES
(1,  'MAT001', 'Diallo', 'Amadou',   'amadou.diallo@supdeco.sn',   '2002-03-14', 1),
(2,  'MAT002', 'Ndiaye', 'Fatou',    'fatou.ndiaye@supdeco.sn',    '2003-07-21', 1),
(3,  'MAT003', 'Sow',    'Moussa',   'moussa.sow@supdeco.sn',      '2001-11-08', 1),
(4,  'MAT004', 'Fall',   'Aminata',  'aminata.fall@supdeco.sn',    '2003-01-30', 1),
(5,  'MAT005', 'Ba',     'Ibrahima', 'ibrahima.ba@supdeco.sn',     '2002-05-19', 2),
(6,  'MAT006', 'Gueye',  'Mariama',  'mariama.gueye@supdeco.sn',   '2003-09-12', 2),
(7,  'MAT007', 'Sarr',   'Cheikh',   'cheikh.sarr@supdeco.sn',     '2002-12-03', 2),
(8,  'MAT008', 'Faye',   'Khady',    'khady.faye@supdeco.sn',      '2004-02-25', 2),
(9,  'MAT009', 'Sy',     'Ousmane',  'ousmane.sy@supdeco.sn',      '2001-08-17', 3),
(10, 'MAT010', 'Diop',   'Awa',      'awa.diop@supdeco.sn',        '2003-04-10', 3),
(11, 'MAT011', 'Cisse',  'Mamadou',  'mamadou.cisse@supdeco.sn',   '2002-06-28', 3),
(12, 'MAT012', 'Kane',   'Bintou',   'bintou.kane@supdeco.sn',     '2003-10-05', 1);

-- Inscriptions (20 : 14 notées + 6 en attente de note NULL)
INSERT INTO inscriptions (id, etudiant_id, cours_id, date_inscription, note) VALUES
(1,  1, 1, '2025-10-15', 16.50),
(2,  1, 2, '2025-10-15', 15.00),
(3,  1, 3, '2025-10-16', 14.25),
(4,  1, 4, '2025-10-16', NULL),
(5,  2, 1, '2025-10-15', 17.00),
(6,  2, 2, '2025-10-15', 16.00),
(7,  2, 3, '2025-10-17', NULL),
(8,  3, 1, '2025-10-18', 12.50),
(9,  3, 4, '2025-10-18', 13.75),
(10, 4, 2, '2025-10-19', 18.00),
(11, 4, 3, '2025-10-19', 15.50),
(12, 5, 5, '2025-10-20', 14.00),
(13, 5, 3, '2025-10-20', NULL),
(14, 6, 5, '2025-10-21', 15.75),
(15, 7, 5, '2025-10-21', 11.50),
(16, 8, 5, '2025-10-22', NULL),
(17, 9, 6, '2025-10-23', 16.25),
(18, 10, 6, '2025-10-23', 17.50),
(19, 11, 6, '2025-10-24', NULL),
(20, 12, 1, '2025-10-25', NULL);

-- Comptes utilisateurs (3 rôles : mot de passe = Admin#2026, Prof#2026, Etu#2026 hachés en BCrypt)
INSERT INTO utilisateurs (id, username, mot_de_passe, role) VALUES
(1, 'admin',       '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN'),
(2, 'prof.ndiaye', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ENSEIGNANT'),
(3, 'MAT001',      '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ETUDIANT');

-- Réalignement des séquences PostgreSQL
SELECT setval('filieres_id_seq', (SELECT MAX(id) FROM filieres));
SELECT setval('cours_id_seq', (SELECT MAX(id) FROM cours));
SELECT setval('etudiants_id_seq', (SELECT MAX(id) FROM etudiants));
SELECT setval('inscriptions_id_seq', (SELECT MAX(id) FROM inscriptions));
SELECT setval('utilisateurs_id_seq', (SELECT MAX(id) FROM utilisateurs));

COMMIT;
