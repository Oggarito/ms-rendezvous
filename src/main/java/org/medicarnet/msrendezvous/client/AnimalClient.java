package org.medicarnet.msrendezvous.client;

import org.medicarnet.msrendezvous.dto.HistoriqueAnimal;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-animal", fallbackFactory = AnimalClientFallback.class)
public interface AnimalClient {
    @GetMapping("/api/animaux/{id}/historique")
    HistoriqueAnimal historique(@PathVariable("id") Long id);
}
