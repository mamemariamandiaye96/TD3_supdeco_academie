package sn.supdeco.academieapi.dto;

import jakarta.validation.constraints.NotNull;

public record InscriptionRequest(
        @NotNull(message = "L'identifiant de l'étudiant est obligatoire")
        Long etudiantId,

        @NotNull(message = "L'identifiant du cours est obligatoire")
        Long coursId
) {}
