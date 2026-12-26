package org.medicarnet.msrendezvous.service;

import org.medicarnet.msrendezvous.client.AnimalClient;
import org.medicarnet.msrendezvous.client.VeterinaireClient;
import org.medicarnet.msrendezvous.dto.ListeAttenteRequest;
import org.medicarnet.msrendezvous.entity.ListeAttente;
import org.medicarnet.msrendezvous.entity.StatutListeAttente;
import org.medicarnet.msrendezvous.exception.ApiException;
import org.medicarnet.msrendezvous.repository.ListeAttenteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class ListeAttenteService {
    private static final Logger log = LoggerFactory.getLogger(ListeAttenteService.class);

    private final ListeAttenteRepository repository;
    private final AnimalClient animaux;
    private final VeterinaireClient veterinaires;

    public ListeAttenteService(ListeAttenteRepository repository, AnimalClient animaux,
                               VeterinaireClient veterinaires) {
        this.repository = repository;
        this.animaux = animaux;
        this.veterinaires = veterinaires;
    }

    public ListeAttente inscrire(ListeAttenteRequest r) {
        veterinaires.getVeterinaire(r.veterinaireId());   // 404 si inconnu

        var historique = animaux.historique(r.animalId());
        if (historique != null && !r.proprietaireId().equals(historique.animal().proprietaireId())) {
            throw new ApiException(HttpStatus.CONFLICT, "Cet animal n'appartient pas a ce proprietaire");
        }
        if (repository.existsByAnimalIdAndVeterinaireIdAndDateSouhaiteeAndStatut(
                r.animalId(), r.veterinaireId(), r.dateSouhaitee(), StatutListeAttente.EN_ATTENTE)) {
            throw new ApiException(HttpStatus.CONFLICT, "Deja inscrit sur la liste d'attente");
        }

        ListeAttente demande = new ListeAttente();
        demande.setAnimalId(r.animalId());
        demande.setProprietaireId(r.proprietaireId());
        demande.setVeterinaireId(r.veterinaireId());
        demande.setDateSouhaitee(r.dateSouhaitee());
        demande.setMotif(r.motif());
        return repository.save(demande);
    }

    public List<ListeAttente> consulter(Long veterinaireId, LocalDate date) {
        return repository.findByVeterinaireIdAndDateSouhaiteeOrderByDateInscription(veterinaireId, date);
    }

    /** Appele apres une annulation : previent le premier inscrit. */
    public void notifierPremier(Long veterinaireId, LocalDate date) {
        repository.findByVeterinaireIdAndDateSouhaiteeAndStatutOrderByDateInscription(
                        veterinaireId, date, StatutListeAttente.EN_ATTENTE)
                .stream().findFirst().ifPresent(demande -> {
                    demande.setStatut(StatutListeAttente.NOTIFIE);
                    repository.save(demande);
                    // notification simulee par un log
                    log.info("NOTIFICATION : proprietaire {}, un creneau s'est libere le {} (veterinaire {})",
                            demande.getProprietaireId(), date, veterinaireId);
                });
    }
}
