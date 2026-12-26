package org.medicarnet.msrendezvous.client;

import feign.FeignException;
import org.medicarnet.msrendezvous.exception.ApiException;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class ProprietaireClientFallback implements FallbackFactory<ProprietaireClient> {
    @Override
    public ProprietaireClient create(Throwable cause) {
        return id -> {
            introuvable(cause, "Proprietaire " + id + " introuvable");
            return null;   // panne : timeout, erreur 5xx ou circuit ouvert
        };
    }

    // Un 404 n'est pas une panne
    private void introuvable(Throwable cause, String message) {
        if (cause instanceof FeignException.NotFound) {
            throw new ApiException(HttpStatus.NOT_FOUND, message);
        }
    }
}
