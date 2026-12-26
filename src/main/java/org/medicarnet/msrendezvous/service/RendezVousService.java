package org.medicarnet.msrendezvous.service;

import org.medicarnet.msrendezvous.client.*;
import org.medicarnet.msrendezvous.dto.RendezVousRequest;
import org.medicarnet.msrendezvous.entity.RendezVous;
import org.medicarnet.msrendezvous.entity.StatutRendezVous;
import org.medicarnet.msrendezvous.exception.ApiException;
import org.medicarnet.msrendezvous.repository.RendezVousRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class RendezVousService {
    private final RendezVousRepository repository;
    private final ProprietaireClient proprietaires;
    private final VeterinaireClient veterinaires;
    private final AnimalClient animaux;
    private final ListeAttenteService listeAttente;

    @Value("${medicarnet.rendezvous.duree-minutes:30}")
    private int duree;

    public RendezVousService(RendezVousRepository repository, ProprietaireClient proprietaires,
                             VeterinaireClient veterinaires, AnimalClient animaux,
                             ListeAttenteService listeAttente) {
        this.repository = repository;
        this.proprietaires = proprietaires;
        this.veterinaires = veterinaires;
        this.animaux = animaux;
        this.listeAttente = listeAttente;
    }

    public synchronized RendezVous reserver(RendezVousRequest r) {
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
        String avertissement = verifier(r.animalId(), r.proprietaireId(),
                r.veterinaireId(), r.dateHeure());
        rdv.setAvertissement(avertissement);
        rdv.setStatut(avertissement == null
                ? StatutRendezVous.PLANIFIE : StatutRendezVous.EN_ATTENTE_VALIDATION);
        return repository.save(rdv);
    }

    /** null = tout est verifie ; sinon la liste de ce qui n'a pas pu l'etre. */
    private String verifier(Long animalId, Long proprietaireId, Long veterinaireId,
                            LocalDateTime dateHeure) {
        List<String> manques = new ArrayList<>();

        var proprietaire = proprietaires.getProprietaire(proprietaireId);
        if (proprietaire == null) {
            manques.add("proprietaire non verifie");
        } else if (!proprietaire.actif()) {
            throw new ApiException(HttpStatus.CONFLICT, "Compte proprietaire desactive");
        }

        var historique = animaux.historique(animalId);
        if (historique == null) {
            manques.add("historique indisponible");
        } else if (!proprietaireId.equals(historique.animal().proprietaireId())) {
            throw new ApiException(HttpStatus.CONFLICT, "Cet animal n'appartient pas a ce proprietaire");
        }

        var dispo = veterinaires.disponibilites(veterinaireId, dateHeure.toLocalDate());
        if (dispo == null) {
            manques.add("horaires non verifies");
        } else if (dispo.creneaux().stream().noneMatch(c -> c.debut().equals(dateHeure))) {
            throw new ApiException(HttpStatus.CONFLICT, "Creneau hors horaires du veterinaire");
        }

        return manques.isEmpty() ? null : String.join(", ", manques);
    }

    @Scheduled(fixedDelayString = "${medicarnet.revalidation.intervalle-ms:60000}")
    public void revalider() {
        for (RendezVous rdv : repository.findByStatut(StatutRendezVous.EN_ATTENTE_VALIDATION)) {
            try {
                String avertissement = verifier(rdv.getAnimalId(), rdv.getProprietaireId(),
                        rdv.getVeterinaireId(), rdv.getDateHeure());
                rdv.setAvertissement(avertissement);
                if (avertissement == null) {
                    rdv.setStatut(StatutRendezVous.PLANIFIE);
                }
            } catch (ApiException e) {
                // une regle n'est pas respectee : le rendez-vous est annule avec la raison
                rdv.setStatut(StatutRendezVous.ANNULE);
                rdv.setAvertissement(e.getMessage());
            }
            repository.save(rdv);
        }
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
        RendezVous annule = repository.save(rdv);
        if (rdv.getDateHeure().isAfter(LocalDateTime.now())) {
            listeAttente.notifierPremier(rdv.getVeterinaireId(), rdv.getDateHeure().toLocalDate());
        }
        return annule;
    }
}
