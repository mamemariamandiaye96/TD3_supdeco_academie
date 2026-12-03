package sn.supdeco.academieapi.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sn.supdeco.academieapi.entity.*;
import sn.supdeco.academieapi.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@Profile("dev")
public class DonneesInitiales implements CommandLineRunner {

    private final FiliereRepository filieres;
    private final CoursRepository coursRepository;
    private final EtudiantRepository etudiants;
    private final InscriptionRepository inscriptions;
    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder passwordEncoder;

    public DonneesInitiales(FiliereRepository filieres,
                            CoursRepository coursRepository,
                            EtudiantRepository etudiants,
                            InscriptionRepository inscriptions,
                            UtilisateurRepository utilisateurs,
                            PasswordEncoder passwordEncoder) {
        this.filieres = filieres;
        this.coursRepository = coursRepository;
        this.etudiants = etudiants;
        this.inscriptions = inscriptions;
        this.utilisateurs = utilisateurs;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Création des comptes utilisateurs du TD 4 (indépendante des filières déjà présentes)
        if (utilisateurs.count() == 0) {
            utilisateurs.saveAll(List.of(
                    new Utilisateur("admin", passwordEncoder.encode("Admin#2026"), Role.ADMIN),
                    new Utilisateur("prof.ndiaye", passwordEncoder.encode("Prof#2026"), Role.ENSEIGNANT),
                    new Utilisateur("MAT001", passwordEncoder.encode("Etu#2026"), Role.ETUDIANT)
            ));
        }

        if (filieres.count() > 0) {
            return; // Évite les doublons au redémarrage avec ddl-auto=update
        }

        // 1. 2 Filières
        Filiere gl = new Filiere();
        gl.setCode("GL");
        gl.setLibelle("Génie Logiciel");

        Filiere miage = new Filiere();
        miage.setCode("MIAGE");
        miage.setLibelle("Méthodes Informatiques Appliquées à la Gestion");

        filieres.saveAll(List.of(gl, miage));

        // 2. 4 Cours
        Cours web = new Cours(null, "INF401", "Développement Web Full-Stack", 4);
        Cours bd = new Cours(null, "INF402", "Bases de Données Avancées", 3);
        Cours ia = new Cours(null, "INF403", "Intelligence Artificielle", 3);
        Cours gestion = new Cours(null, "MGT401", "Gestion de Projet Agile", 2);

        coursRepository.saveAll(List.of(web, bd, ia, gestion));

        // 3. 4 Étudiants
        Etudiant moussa = creerEtudiant("MAT001", "Diallo", "Moussa", "moussa.diallo@supdeco.sn", LocalDate.of(2001, 5, 12), gl);
        Etudiant fatou = creerEtudiant("MAT002", "Ndiaye", "Fatou", "fatou.ndiaye@supdeco.sn", LocalDate.of(2002, 8, 23), gl);
        Etudiant ibrahima = creerEtudiant("MAT003", "Sow", "Ibrahima", "ibrahima.sow@supdeco.sn", LocalDate.of(2000, 11, 3), miage);
        Etudiant aissatou = creerEtudiant("MAT004", "Ba", "Aïssatou", "aissatou.ba@supdeco.sn", LocalDate.of(2001, 2, 19), miage);

        etudiants.saveAll(List.of(moussa, fatou, ibrahima, aissatou));

        // 4. Inscriptions avec notes
        inscriptions.saveAll(List.of(
                creerInscription(moussa, web, new BigDecimal("15.50")),
                creerInscription(moussa, bd, new BigDecimal("14.00")),
                creerInscription(fatou, web, new BigDecimal("17.00")),
                creerInscription(fatou, ia, null), // Note pas encore saisie
                creerInscription(ibrahima, gestion, new BigDecimal("13.50")),
                creerInscription(aissatou, bd, new BigDecimal("16.00"))
        ));
    }

    private Etudiant creerEtudiant(String matricule, String nom, String prenom, String email, LocalDate dob, Filiere f) {
        Etudiant e = new Etudiant();
        e.setMatricule(matricule);
        e.setNom(nom);
        e.setPrenom(prenom);
        e.setEmail(email);
        e.setDateNaissance(dob);
        e.setFiliere(f);
        return e;
    }

    private Inscription creerInscription(Etudiant e, Cours c, BigDecimal note) {
        Inscription i = new Inscription();
        i.setEtudiant(e);
        i.setCours(c);
        i.setNote(note);
        return i;
    }
}
