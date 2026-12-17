package sn.supdeco.academieapi.event;

public record InscriptionCreeeEvent(
        String email,
        String nomComplet,
        String codeCours,
        String intituleCours
) {}