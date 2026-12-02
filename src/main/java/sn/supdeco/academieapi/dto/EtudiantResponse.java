package sn.supdeco.academieapi.dto;

import sn.supdeco.academieapi.entity.Etudiant;
import java.time.LocalDate;

public record EtudiantResponse(
        Long id,
        String matricule,
        String nom,
        String prenom,
        String email,
        LocalDate dateNaissance,
        String filiereCode,
        String filiereLibelle
) {
    public static EtudiantResponse from(Etudiant e) {
        return new EtudiantResponse(
                e.getId(),
                e.getMatricule(),
                e.getNom(),
                e.getPrenom(),
                e.getEmail(),
                e.getDateNaissance(),
                e.getFiliere().getCode(),
                e.getFiliere().getLibelle()
        );
    }
}
