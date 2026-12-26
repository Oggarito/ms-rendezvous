package org.medicarnet.msrendezvous.controller;

import org.medicarnet.msrendezvous.entity.RappelVaccin;
import org.medicarnet.msrendezvous.exception.ApiException;
import org.medicarnet.msrendezvous.service.RappelService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/rappels")
public class RappelController {
    private final RappelService service;

    public RappelController(RappelService service) {
        this.service = service;
    }

    @GetMapping
    public List<RappelVaccin> lister(@RequestParam("proprietaireId") Long proprietaireId,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        if ("PROPRIETAIRE".equals(role) && !String.valueOf(proprietaireId).equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
        return service.duProprietaire(proprietaireId);
    }
}
