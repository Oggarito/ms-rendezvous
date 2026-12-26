package org.medicarnet.msrendezvous.client;

import org.medicarnet.msrendezvous.dto.DisponibilitesDto;
import org.medicarnet.msrendezvous.dto.VeterinaireDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDate;

@FeignClient(name = "ms-veterinaire", fallbackFactory = VeterinaireClientFallback.class)
public interface VeterinaireClient {
    @GetMapping("/api/veterinaires/{id}")
    VeterinaireDto getVeterinaire(@PathVariable("id") Long id);

    @GetMapping("/api/veterinaires/{id}/disponibilites")
    DisponibilitesDto disponibilites(@PathVariable("id") Long id,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);
}
