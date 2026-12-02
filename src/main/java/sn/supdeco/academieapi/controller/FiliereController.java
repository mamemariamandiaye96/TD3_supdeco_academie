package sn.supdeco.academieapi.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import sn.supdeco.academieapi.dto.FiliereRequest;
import sn.supdeco.academieapi.dto.FiliereResponse;
import sn.supdeco.academieapi.service.FiliereService;

import java.util.List;

@RestController
@RequestMapping("/api/filieres")
public class FiliereController {

    private final FiliereService service;

    public FiliereController(FiliereService service) {
        this.service = service;
    }

    @GetMapping
    public List<FiliereResponse> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public FiliereResponse trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FiliereResponse creer(@Valid @RequestBody FiliereRequest req) {
        return service.creer(req);
    }

    @PutMapping("/{id}")
    public FiliereResponse modifier(@PathVariable Long id, @Valid @RequestBody FiliereRequest req) {
        return service.modifier(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
