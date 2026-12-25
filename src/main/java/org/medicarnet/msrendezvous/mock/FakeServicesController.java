package org.medicarnet.msrendezvous.mock;

import org.medicarnet.msrendezvous.dto.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

/** TEMPORAIRE : imite les services de l'equipe. A supprimer a l'integration. */
@RestController
public class FakeServicesController {

    @GetMapping("/api/proprietaires/{id}")
    public ProprietaireDto proprietaire(@PathVariable("id") Long id) {
        return new ProprietaireDto(id, "Test", "Proprietaire", "test@test.tn", "20000000", "EMAIL", true);
    }

    @GetMapping("/api/veterinaires/{id}")
    public VeterinaireDto veterinaire(@PathVariable("id") Long id) {
        return new VeterinaireDto(id, "Ben Salah", "Amira", "CANINE", true);
    }

    @GetMapping("/api/veterinaires/{id}/disponibilites")
    public DisponibilitesDto disponibilites(@PathVariable("id") Long id, @RequestParam("date") String date) {
        LocalDate jour = LocalDate.parse(date);
        var debut = jour.atTime(9, 0);
        return new DisponibilitesDto(id, jour, 30,
                List.of(new DisponibilitesDto.Creneau(debut, debut.plusMinutes(30))), "1 creneau");
    }

    @GetMapping("/api/animaux/{id}/historique")
    public HistoriqueAnimal historique(@PathVariable("id") Long id) {
        var animal = new HistoriqueAnimal.Animal(id, "Rex", "CHIEN", 3L, "ACTIF");
        return new HistoriqueAnimal(animal, List.of(), List.of(), List.of());
    }
}
