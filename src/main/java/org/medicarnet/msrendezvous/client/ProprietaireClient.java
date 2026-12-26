package org.medicarnet.msrendezvous.client;

import org.medicarnet.msrendezvous.dto.ProprietaireDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-proprietaire", fallbackFactory = ProprietaireClientFallback.class)
public interface ProprietaireClient {
    @GetMapping("/api/proprietaires/{id}")
    ProprietaireDto getProprietaire(@PathVariable("id") Long id);
}
