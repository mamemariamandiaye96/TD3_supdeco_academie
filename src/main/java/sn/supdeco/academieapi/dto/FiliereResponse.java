package sn.supdeco.academieapi.dto;

import sn.supdeco.academieapi.entity.Filiere;

public record FiliereResponse(Long id, String code, String libelle) {
    public static FiliereResponse from(Filiere f) {
        return new FiliereResponse(f.getId(), f.getCode(), f.getLibelle());
    }
}
