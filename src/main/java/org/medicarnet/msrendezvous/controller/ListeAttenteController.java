package org.medicarnet.msrendezvous.controller;

import jakarta.validation.Valid;
import org.medicarnet.msrendezvous.dto.ListeAttenteRequest;
import org.medicarnet.msrendezvous.entity.ListeAttente;
import org.medicarnet.msrendezvous.exception.ApiException;
import org.medicarnet.msrendezvous.service.ListeAttenteService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/liste-attente")
public class ListeAttenteController {
    private final ListeAttenteService service;

    public ListeAttenteController(ListeAttenteService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ListeAttente inscrire(@Valid @RequestBody ListeAttenteRequest requete,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        if ("PROPRIETAIRE".equals(role) && !String.valueOf(requete.proprietaireId()).equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
        return service.inscrire(requete);
    }

    @GetMapping
    public List<ListeAttente> consulter(@RequestParam("veterinaireId") Long veterinaireId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        if ("PROPRIETAIRE".equals(role)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Reserve a la clinique");
        }
        return service.consulter(veterinaireId, date);
    }
}
