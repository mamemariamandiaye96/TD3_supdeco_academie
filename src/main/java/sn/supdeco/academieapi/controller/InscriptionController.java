package sn.supdeco.academieapi.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import sn.supdeco.academieapi.dto.InscriptionRequest;
import sn.supdeco.academieapi.dto.InscriptionResponse;
import sn.supdeco.academieapi.dto.NoteRequest;
import sn.supdeco.academieapi.service.InscriptionService;

@RestController
@RequestMapping("/api/inscriptions")
public class InscriptionController {

    private final InscriptionService service;

    public InscriptionController(InscriptionService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InscriptionResponse inscrire(@Valid @RequestBody InscriptionRequest req) {
        return service.inscrire(req);
    }

    @PatchMapping("/{id}/note")
    public InscriptionResponse saisirNote(@PathVariable Long id, @Valid @RequestBody NoteRequest req) {
        return service.saisirNote(id, req);
    }
}
