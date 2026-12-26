package org.medicarnet.msrendezvous.controller;

import jakarta.validation.Valid;
import org.medicarnet.msrendezvous.dto.RendezVousRequest;
import org.medicarnet.msrendezvous.entity.RendezVous;
import org.medicarnet.msrendezvous.exception.ApiException;
import org.medicarnet.msrendezvous.service.RendezVousService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rendezvous")
public class RendezVousController {
    private final RendezVousService service;

    public RendezVousController(RendezVousService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RendezVous reserver(@Valid @RequestBody RendezVousRequest requete,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        verifierProprietaire(requete.proprietaireId(), userId, role);
        return service.reserver(requete);
    }

    @GetMapping
    public List<RendezVous> planning(@RequestParam("veterinaireId") Long veterinaireId,
                                     @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                     @RequestHeader(value = "X-User-Role", required = false) String role) {
        if ("PROPRIETAIRE".equals(role)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Reserve a la clinique");
        }
        return service.planning(veterinaireId, date);
    }
    @PutMapping("/{id}/annulation")
    public RendezVous annuler(@PathVariable("id") Long id,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        verifierProprietaire(service.trouver(id).getProprietaireId(), userId, role);
        return service.annuler(id);
    }

    // Un proprietaire n'agit que sur ses propres rendez-vous
    private void verifierProprietaire(Long proprietaireId, String userId, String role) {
        if ("PROPRIETAIRE".equals(role) && !String.valueOf(proprietaireId).equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
    }
}
