# Supdeco Académie – API REST (Spring Boot)

API REST sécurisée par JWT pour la gestion académique de Supdeco Dakar : filières, cours, étudiants, inscriptions, saisie des notes, calcul des relevés pondérés et export PDF.  
**Auteur :** NDIAYE Mame Mariama — Master 1 MIAGE (Supdeco Dakar)  
**Dépôt GitHub :** https://github.com/mamemariamandiaye96/TD3_supdeco_academie

## Prérequis
- Java 21
- Maven (ou wrapper `./mvnw` inclus)
- PostgreSQL 16 et Docker (pour PostgreSQL et Mailpit)

## Installation et lancement
1. Copier `.env.example` en `.env` et renseigner les valeurs locales.
2. Lancer la base PostgreSQL et le serveur SMTP de test Mailpit :
   ```bash
   docker run -d --name mailpit -p 1025:1025 -p 8025:8025 axllent/mailpit
   psql -U supdeco -d supdeco_db -f database/academie.sql
   ```
3. Démarrer l'API Spring Boot :
   ```bash
   ./mvnw spring-boot:run
   ```
4. Documentation interactive Swagger UI : `http://localhost:8080/swagger-ui.html`  
   Interface web Mailpit (e-mails de confirmation) : `http://localhost:8025`

## Comptes de démonstration

| Rôle | Identifiant | Mot de passe | Droits principaux |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin` | `Admin#2026` | Tous les droits (CRUD cours, création étudiants, inscriptions, notes, export PDF) |
| **ENSEIGNANT** | `prof.ndiaye` | `Prof#2026` | Consultation cours/étudiants, inscription, saisie des notes, export PDF |
| **ETUDIANT** | `MAT001` | `Etu#2026` | Consultation cours, relevé personnel (`GET /api/me/releve`) et export PDF |

## Tests et qualité
```bash
./mvnw verify
```
16 tests automatisés (JUnit 5, Mockito, Spring Security MockMvc) : calcul de moyenne pondérée, services métiers, JWT et sécurité HTTP (`401` / `403`).

## Structure du projet
```text
├── database/
│   └── academie.sql              # Script SQL complet (schéma, contraintes CHECK, données, BCrypt)
├── src/main/java/sn/supdeco/academieapi/
│   ├── config/                   # SecurityConfig (JWT, CORS, Content-Disposition, matrice des droits)
│   ├── controller/               # Contrôleurs REST (/api/auth, /api/cours, /api/etudiants, /api/me)
│   ├── dto/                      # Records DTO et Bean Validation
│   ├── entity/                   # Entités JPA (Filiere, Cours, Etudiant, Inscription, Utilisateur)
│   ├── event/                    # InscriptionCreeeEvent et NotificationInscriptionListener (@Async)
│   ├── exception/                # Gestion globale des erreurs au format RFC 7807 (ProblemDetail)
│   ├── repository/               # Interfaces Spring Data JPA
│   ├── service/                  # Logique métier et RelevePdfService (OpenPDF)
│   └── util/                     # CalculMoyenne
└── src/test/java/                # 16 tests automatisés
```

## Fonctionnalités bonus réalisées
- [x] Export PDF des relevés de notes (OpenPDF : `GET /api/me/releve/pdf` et `GET /api/etudiants/{id}/releve/pdf`)
- [x] E-mail de confirmation d'inscription (Spring Mail + événement asynchrone `AFTER_COMMIT` + Mailpit)
