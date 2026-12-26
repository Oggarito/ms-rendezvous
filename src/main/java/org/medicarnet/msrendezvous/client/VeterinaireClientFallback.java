package org.medicarnet.msrendezvous.client;

import feign.FeignException;
import org.medicarnet.msrendezvous.dto.DisponibilitesDto;
import org.medicarnet.msrendezvous.dto.VeterinaireDto;
import org.medicarnet.msrendezvous.exception.ApiException;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

@Component
public class VeterinaireClientFallback implements FallbackFactory<VeterinaireClient> {
    @Override
    public VeterinaireClient create(Throwable cause) {
        return new VeterinaireClient() {
            @Override
            public VeterinaireDto getVeterinaire(Long id) {
                introuvable(cause, "Veterinaire " + id + " introuvable");
                return null;
            }

            @Override
            public DisponibilitesDto disponibilites(Long id, LocalDate date) {
                introuvable(cause, "Veterinaire " + id + " introuvable");
                return null;
            }
        };
    }

    // Un 404 n'est pas une panne
    private void introuvable(Throwable cause, String message) {
        if (cause instanceof FeignException.NotFound) {
            throw new ApiException(HttpStatus.NOT_FOUND, message);
        }
    }
}
