package sn.supdeco.academieapi.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.supdeco.academieapi.dto.InscriptionRequest;
import sn.supdeco.academieapi.dto.InscriptionResponse;
import sn.supdeco.academieapi.dto.NoteRequest;
import sn.supdeco.academieapi.entity.Cours;
import sn.supdeco.academieapi.entity.Etudiant;
import sn.supdeco.academieapi.entity.Inscription;
import sn.supdeco.academieapi.event.InscriptionCreeeEvent;
import sn.supdeco.academieapi.exception.ConflictException;
import sn.supdeco.academieapi.exception.ResourceNotFoundException;
import sn.supdeco.academieapi.repository.CoursRepository;
import sn.supdeco.academieapi.repository.EtudiantRepository;
import sn.supdeco.academieapi.repository.InscriptionRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class InscriptionService {

    private final InscriptionRepository inscriptions;
    private final EtudiantRepository etudiants;
    private final CoursRepository coursRepository;
    private final ApplicationEventPublisher eventPublisher;

    public InscriptionService(InscriptionRepository inscriptions,
                              EtudiantRepository etudiants,
                              CoursRepository coursRepository,
                              ApplicationEventPublisher eventPublisher) {
        this.inscriptions = inscriptions;
        this.etudiants = etudiants;
        this.coursRepository = coursRepository;
        this.eventPublisher = eventPublisher;
    }

    public List<InscriptionResponse> findDetailleesParEtudiant(Long etudiantId) {
        if (!etudiants.existsById(etudiantId)) {
            throw new ResourceNotFoundException("Étudiant", etudiantId);
        }
        return inscriptions.findByEtudiantId(etudiantId)
                .stream()
                .map(InscriptionResponse::from)
                .toList();
    }

    @Transactional
    public InscriptionResponse inscrire(InscriptionRequest req) {
        Etudiant etudiant = etudiants.findById(req.etudiantId())
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", req.etudiantId()));
        Cours cours = coursRepository.findById(req.coursId())
                .orElseThrow(() -> new ResourceNotFoundException("Cours", req.coursId()));

        if (inscriptions.existsByEtudiantIdAndCoursId(req.etudiantId(), req.coursId())) {
            throw new ConflictException("L'étudiant est déjà inscrit à ce cours");
        }

        Inscription inscription = new Inscription();
        inscription.setEtudiant(etudiant);
        inscription.setCours(cours);

        Inscription enregistree = inscriptions.save(inscription);

        eventPublisher.publishEvent(new InscriptionCreeeEvent(
                etudiant.getEmail(),
                etudiant.getPrenom() + " " + etudiant.getNom(),
                cours.getCode(),
                cours.getIntitule()
        ));

        return InscriptionResponse.from(enregistree);
    }

    @Transactional
    public InscriptionResponse saisirNote(Long id, NoteRequest req) {
        Inscription inscription = inscriptions.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inscription", id));
        inscription.setNote(req.note());
        return InscriptionResponse.from(inscription);
    }
}