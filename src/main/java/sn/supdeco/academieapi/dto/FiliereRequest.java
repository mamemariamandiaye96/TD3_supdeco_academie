package sn.supdeco.academieapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FiliereRequest(
        @NotBlank(message = "Le code est obligatoire")
        @Size(max = 20, message = "Le code ne dépasse pas 20 caractères")
        String code,

        @NotBlank(message = "Le libellé est obligatoire")
        @Size(max = 150)
        String libelle
) {}
