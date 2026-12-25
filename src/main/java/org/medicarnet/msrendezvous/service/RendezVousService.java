package org.medicarnet.msrendezvous.service;

import org.medicarnet.msrendezvous.client.*;
import org.medicarnet.msrendezvous.dto.RendezVousRequest;
import org.medicarnet.msrendezvous.entity.RendezVous;
import org.medicarnet.msrendezvous.entity.StatutRendezVous;
import org.medicarnet.msrendezvous.exception.ApiException;
import org.medicarnet.msrendezvous.repository.RendezVousRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class RendezVousService {
    private final RendezVousRepository repository;
    private final ProprietaireClient proprietaires;
    private final VeterinaireClient veterinaires;
    private final AnimalClient animaux;

    @Value("${medicarnet.rendezvous.duree-minutes:30}")
    private int duree;

    public RendezVousService(RendezVousRepository repository, ProprietaireClient proprietaires,
                             VeterinaireClient veterinaires, AnimalClient animaux) {
        this.repository = repository;
        this.proprietaires = proprietaires;
        this.veterinaires = veterinaires;
        this.animaux = animaux;
    }

    public RendezVous reserver(RendezVousRequest r) {
        if (!proprietaires.getProprietaire(r.proprietaireId()).actif()) {
            throw new ApiException(HttpStatus.CONFLICT, "Compte proprietaire desactive");
        }

        var historique = animaux.historique(r.animalId());
        if (!r.proprietaireId().equals(historique.animal().proprietaireId())) {
            throw new ApiException(HttpStatus.CONFLICT, "Cet animal n'appartient pas a ce proprietaire");
        }

        boolean creneauValide = veterinaires
                .disponibilites(r.veterinaireId(), r.dateHeure().toLocalDate())
                .creneaux().stream()
                .anyMatch(c -> c.debut().equals(r.dateHeure()));
        if (!creneauValide) {
            throw new ApiException(HttpStatus.CONFLICT, "Creneau hors horaires du veterinaire");
        }

        LocalDateTime apres = r.dateHeure().minusMinutes(duree);
        LocalDateTime avant = r.dateHeure().plusMinutes(duree);
        if (repository.existsByVeterinaireIdAndStatutNotAndDateHeureAfterAndDateHeureBefore(
                r.veterinaireId(), StatutRendezVous.ANNULE, apres, avant)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ce creneau est deja pris");
        }
        if (repository.existsByAnimalIdAndStatutNotAndDateHeureAfterAndDateHeureBefore(
                r.animalId(), StatutRendezVous.ANNULE, apres, avant)) {
            throw new ApiException(HttpStatus.CONFLICT, "Cet animal a deja un rendez-vous a cette heure");
        }

        RendezVous rdv = new RendezVous();
        rdv.setAnimalId(r.animalId());
        rdv.setProprietaireId(r.proprietaireId());
        rdv.setVeterinaireId(r.veterinaireId());
        rdv.setDateHeure(r.dateHeure());
        rdv.setDuree(duree);
        rdv.setMotif(r.motif());
        rdv.setStatut(StatutRendezVous.PLANIFIE);
        return repository.save(rdv);
    }

    public List<RendezVous> planning(Long veterinaireId, LocalDate date) {
        return repository.findByVeterinaireIdAndDateHeureBetween(
                veterinaireId, date.atStartOfDay(), date.atTime(LocalTime.MAX.withNano(0)));
    }

    public RendezVous trouver(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ApiException(HttpStatus.NOT_FOUND, "Rendez-vous " + id + " introuvable"));
    }

    public RendezVous annuler(Long id) {
        RendezVous rdv = trouver(id);
        if (rdv.getStatut() == StatutRendezVous.ANNULE || rdv.getStatut() == StatutRendezVous.TERMINE) {
            throw new ApiException(HttpStatus.CONFLICT, "Ce rendez-vous ne peut plus etre annule");
        }
        rdv.setAnnulationTardive(LocalDateTime.now().isAfter(rdv.getDateHeure().minusHours(2)));
        rdv.setStatut(StatutRendezVous.ANNULE);
        return repository.save(rdv);
    }
}
