package sn.supdeco.academieapi.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import sn.supdeco.academieapi.dto.EtudiantRequest;
import sn.supdeco.academieapi.dto.EtudiantResponse;
import sn.supdeco.academieapi.dto.InscriptionResponse;
import sn.supdeco.academieapi.service.EtudiantService;
import sn.supdeco.academieapi.service.InscriptionService;

import java.util.List;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantController {

    private final EtudiantService service;
    private final InscriptionService inscriptionService;

    public EtudiantController(EtudiantService service, InscriptionService inscriptionService) {
        this.service = service;
        this.inscriptionService = inscriptionService;
    }

    @GetMapping
    public Page<EtudiantResponse> lister(
            @RequestParam(required = false) String filiereCode,
            @PageableDefault(size = 10) Pageable pageable) {
        return service.lister(filiereCode, pageable);
    }

    @GetMapping("/{id}")
    public EtudiantResponse trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantResponse creer(@Valid @RequestBody EtudiantRequest req) {
        return service.creer(req);
    }

    @GetMapping("/{id}/inscriptions")
    @PreAuthorize("hasAnyRole('ADMIN','ENSEIGNANT')")
    public List<InscriptionResponse> inscriptions(@PathVariable Long id) {
        return inscriptionService.findDetailleesParEtudiant(id);
    }
}
