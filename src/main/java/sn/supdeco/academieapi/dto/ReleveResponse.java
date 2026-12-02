package sn.supdeco.academieapi.dto;

import java.math.BigDecimal;
import java.util.List;

public record ReleveResponse(
        EtudiantResponse etudiant,
        List<InscriptionResponse> inscriptions,
        BigDecimal moyennePonderee
) {}
