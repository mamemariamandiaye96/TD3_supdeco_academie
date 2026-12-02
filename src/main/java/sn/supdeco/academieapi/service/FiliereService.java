package sn.supdeco.academieapi.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.supdeco.academieapi.dto.FiliereRequest;
import sn.supdeco.academieapi.dto.FiliereResponse;
import sn.supdeco.academieapi.entity.Filiere;
import sn.supdeco.academieapi.exception.ConflictException;
import sn.supdeco.academieapi.exception.ResourceNotFoundException;
import sn.supdeco.academieapi.repository.FiliereRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class FiliereService {

    private final FiliereRepository filieres;

    public FiliereService(FiliereRepository filieres) {
        this.filieres = filieres;
    }

    public List<FiliereResponse> lister() {
        return filieres.findAll().stream().map(FiliereResponse::from).toList();
    }

    public FiliereResponse trouver(Long id) {
        return FiliereResponse.from(charger(id));
    }

    @Transactional
    public FiliereResponse creer(FiliereRequest req) {
        if (filieres.existsByCode(req.code())) {
            throw new ConflictException("Le code de filière existe déjà : " + req.code());
        }
        Filiere f = new Filiere();
        f.setCode(req.code());
        f.setLibelle(req.libelle());
        return FiliereResponse.from(filieres.save(f));
    }

    @Transactional
    public FiliereResponse modifier(Long id, FiliereRequest req) {
        Filiere f = charger(id);
        if (filieres.existsByCodeAndIdNot(req.code(), id)) {
            throw new ConflictException("Le code " + req.code() + " est déjà utilisé");
        }
        f.setCode(req.code());
        f.setLibelle(req.libelle());
        return FiliereResponse.from(filieres.save(f));
    }

    @Transactional
    public void supprimer(Long id) {
        charger(id);
        filieres.deleteById(id);
        filieres.flush(); // Force l'exécution SQL pour attraper DataIntegrityViolationException ici
    }

    private Filiere charger(Long id) {
        return filieres.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filière", id));
    }
}
