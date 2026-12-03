Objectifs:
- Configurer et Tester un projet Spring Boot avec starters
Prerequis:
- Installer le JDK 21 (17 au minimum), 
- Maven (ou Gradle) 
- IntelliJ IDEA. 
- Réviser la programmation orientée objet en Java (interfaces, classes abstraites, collections). 
- Vérifier avec java -version et mvn -v.
Commandes de lancement:
  mvn spring-boot:run   # Démarre l'application depuis Maven
  mvn spring-boot:run -Dspring-boot.run.profiles=dev  # Idem, avec un profil explicite
  mvn clean package puis java -jar target/academie-api.jar  # Construit puis lance le JAR exécutable
  java -jar academie-api.jar --server.port=9090  # Surcharge une propriété
URL de test:
-  http://localhost:8080/api/ping
- http://localhost:8080/actuator/health

Fusionnez develop dans main, posez le tag td1 et poussez :
- git tag td1 
- git push origin main develop --tags
----Reponses aux questions ---
--Question1:--
 Le côté propriétaire est le côté @ManyToOne avec  Etudiant pour la relation avec Filiere, et Inscription pour les relations avec Etudiant et Cours.
 En base de données, on le reconnaît par la présence de la colonne de clé étrangère (FOREIGN KEY) dans la table correspondante (par exemple filiere_id dans la table etudiants)
--Question2:--
Il faut appeler save() parce que la méthode est annotée avec @Transactional : l'entité Inscription récupérée via findById() est managée (suivie) par le contexte de persistance JPA.Et grâce au mécanisme de dirty checking, Hibernate détecte automatiquement la modification de l'attribut note et exécute la requête SQL UPDATE lors du commit de la transaction, sans appel explicite à save()
--Question3:
@Transactional n'a aucun effet dans ces cas:
• Appel interne (self-invocation) : lorsqu'une méthode d'une classe appelle une autre méthode @Transactional de la même classe via this (contournement du proxy Spring AOP).
• Méthode non publique : si l'annotation est placée sur une méthode private, protected ou package-private.
• Exception vérifiée (Checked Exception) : par défaut, Spring ne déclenche un rollback que sur les exceptions non vérifiées (RuntimeException et Error), pas sur les Exception vérifiées (sauf si rollbackFor = Exception.class est précisé).
--Question4--
Inscription est une entité et non un simple manytomany car :
En Appel interne (self-invocation) : lorsqu'une méthode d'une classe appelle une autre méthode @Transactional de la même classe via this (contournement du proxy Spring AOP).
En Méthode non publique : si l'annotation est placée sur une méthode private, protected ou package-private.
• Exception vérifiée (Checked Exception) : par défaut, Spring ne déclenche un rollback que sur les exceptions non vérifiées (RuntimeException et Error), pas sur les Exception vérifiées (sauf si rollbackFor = Exception.class est précisé).
Pour TD2:
Lien swagger: http://localhost:8080/swagger-ui.html
Lien OpenApi: http://localhost:8080/v3/api-docs
-- Mot de passe --
{
  "username": "admin",
  "motDePasse": "Admin#2026"
}
