package sn.supdeco.academieapi.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import sn.supdeco.academieapi.entity.Etudiant;
import sn.supdeco.academieapi.repository.EtudiantRepository;
import sn.supdeco.academieapi.service.RelevePdfService;
import sn.supdeco.academieapi.util.CalculMoyenne;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/me")
public class MeController {

    private final EtudiantRepository etudiantRepository;
    private final RelevePdfService relevePdfService;

    public MeController(EtudiantRepository etudiantRepository, RelevePdfService relevePdfService) {
        this.etudiantRepository = etudiantRepository;
        this.relevePdfService = relevePdfService;
    }

    @GetMapping("/releve")
    public Map<String, Object> monReleve(Authentication authentication) {
        String matricule = authentication.getName();

        Etudiant etudiant = etudiantRepository.findByMatricule(matricule)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Étudiant introuvable : " + matricule));

        BigDecimal moyenne = CalculMoyenne.ponderee(etudiant.getInscriptions()).orElse(null);

        List<Map<String, Object>> notes = etudiant.getInscriptions().stream()
                .map(i -> {
                    Map<String, Object> ligne = new LinkedHashMap<>();
                    ligne.put("codeCours", i.getCours().getCode());
                    ligne.put("intitule", i.getCours().getIntitule());
                    ligne.put("credits", i.getCours().getCredits());
                    ligne.put("note", i.getNote());
                    return ligne;
                })
                .toList();

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("matricule", etudiant.getMatricule());
        reponse.put("nom", etudiant.getNom());
        reponse.put("prenom", etudiant.getPrenom());
        reponse.put("filiere", etudiant.getFiliere().getLibelle());
        reponse.put("moyenne", moyenne);
        reponse.put("notes", notes);

        return reponse;
    }

    @GetMapping("/releve/pdf")
    public ResponseEntity<byte[]> monRelevePdf(Authentication authentication) {
        String matricule = authentication.getName();
        byte[] pdf = relevePdfService.genererPourMatricule(matricule);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"releve-" + matricule + ".pdf\"")
                .body(pdf);
    }
}