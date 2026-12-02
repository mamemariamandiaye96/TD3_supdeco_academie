package sn.supdeco.academieapi.dto;

import sn.supdeco.academieapi.entity.Inscription;
import java.math.BigDecimal;
import java.time.LocalDate;

public record InscriptionResponse(
        Long id,
        Long etudiantId,
        String etudiantMatricule,
        Long coursId,
        String coursCode,
        String coursIntitule,
        int credits,
        BigDecimal note,
        LocalDate dateInscription
) {
    public static InscriptionResponse from(Inscription i) {
        return new InscriptionResponse(
                i.getId(),
                i.getEtudiant().getId(),
                i.getEtudiant().getMatricule(),
                i.getCours().getId(),
                i.getCours().getCode(),
                i.getCours().getIntitule(),
                i.getCours().getCredits(),
                i.getNote(),
                i.getDateInscription()
        );
    }
}
