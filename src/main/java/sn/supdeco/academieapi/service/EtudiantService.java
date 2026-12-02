package sn.supdeco.academieapi.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.supdeco.academieapi.dto.EtudiantRequest;
import sn.supdeco.academieapi.dto.EtudiantResponse;
import sn.supdeco.academieapi.entity.Etudiant;
import sn.supdeco.academieapi.entity.Filiere;
import sn.supdeco.academieapi.exception.ConflictException;
import sn.supdeco.academieapi.exception.ResourceNotFoundException;
import sn.supdeco.academieapi.repository.EtudiantRepository;
import sn.supdeco.academieapi.repository.FiliereRepository;

@Service
@Transactional(readOnly = true)
public class EtudiantService {

    private final EtudiantRepository etudiants;
    private final FiliereRepository filieres;

    public EtudiantService(EtudiantRepository etudiants, FiliereRepository filieres) {
        this.etudiants = etudiants;
        this.filieres = filieres;
    }

    public Page<EtudiantResponse> lister(String filiereCode, Pageable pageable) {
        Page<Etudiant> page = (filiereCode == null || filiereCode.isBlank())
                ? etudiants.findAll(pageable)
                : etudiants.findByFiliereCode(filiereCode, pageable);
        return page.map(EtudiantResponse::from);
    }

    public EtudiantResponse trouver(Long id) {
        Etudiant e = etudiants.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", id));
        return EtudiantResponse.from(e);
    }

    @Transactional
    public EtudiantResponse creer(EtudiantRequest req) {
        if (etudiants.existsByMatricule(req.matricule())) {
            throw new ConflictException("Matricule déjà utilisé : " + req.matricule());
        }
        if (etudiants.existsByEmail(req.email())) {
            throw new ConflictException("Email déjà utilisé : " + req.email());
        }
        Filiere filiere = filieres.findById(req.filiereId())
                .orElseThrow(() -> new ResourceNotFoundException("Filière", req.filiereId()));

        Etudiant e = new Etudiant();
        e.setMatricule(req.matricule());
        e.setNom(req.nom());
        e.setPrenom(req.prenom());
        e.setEmail(req.email());
        e.setDateNaissance(req.dateNaissance());
        e.setFiliere(filiere);

        return EtudiantResponse.from(etudiants.save(e));
    }
}
