package sn.supdeco.academieapi.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record EtudiantRequest(
        @NotBlank(message = "Le matricule est obligatoire")
        @Size(max = 30)
        String matricule,

        @NotBlank(message = "Le nom est obligatoire")
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        String prenom,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        String email,

        @Past(message = "La date de naissance doit être dans le passé")
        LocalDate dateNaissance,

        @NotNull(message = "L'identifiant de la filière est obligatoire")
        Long filiereId
) {}
