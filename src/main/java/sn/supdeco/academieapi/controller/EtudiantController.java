package sn.supdeco.academieapi.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import sn.supdeco.academieapi.dto.EtudiantRequest;
import sn.supdeco.academieapi.dto.EtudiantResponse;
import sn.supdeco.academieapi.service.EtudiantService;

@RestController
@RequestMapping("/api/etudiants")
public class EtudiantController {

    private final EtudiantService service;

    public EtudiantController(EtudiantService service) {
        this.service = service;
    }

    @GetMapping
    public Page<EtudiantResponse> lister(
            @RequestParam(required = false) String filiere,
            @PageableDefault(size = 10) Pageable pageable) {
        return service.lister(filiere, pageable);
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
}
