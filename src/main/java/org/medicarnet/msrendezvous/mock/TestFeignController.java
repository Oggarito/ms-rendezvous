package org.medicarnet.msrendezvous.mock;

import org.medicarnet.msrendezvous.client.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.Map;

/** TEMPORAIRE : verifie les 3 appels Feign. */
@RestController
public class TestFeignController {
    private final ProprietaireClient proprietaires;
    private final VeterinaireClient veterinaires;
    private final AnimalClient animaux;

    public TestFeignController(ProprietaireClient p, VeterinaireClient v, AnimalClient a) {
        this.proprietaires = p;
        this.veterinaires = v;
        this.animaux = a;
    }

    @GetMapping("/test/feign")
    public Map<String, Object> test() {
        return Map.of(
                "proprietaire", proprietaires.getProprietaire(3L),
                "disponibilites", veterinaires.disponibilites(1L, LocalDate.of(2027, 1, 4)),
                "animal", animaux.historique(12L));
    }
}
