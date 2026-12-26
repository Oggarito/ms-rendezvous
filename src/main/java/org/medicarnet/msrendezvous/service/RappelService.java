package org.medicarnet.msrendezvous.service;

import org.medicarnet.msrendezvous.client.ProprietaireClient;
import org.medicarnet.msrendezvous.entity.RappelVaccin;
import org.medicarnet.msrendezvous.entity.StatutRappel;
import org.medicarnet.msrendezvous.events.VaccinEffectue;
import org.medicarnet.msrendezvous.exception.ApiException;
import org.medicarnet.msrendezvous.repository.RappelVaccinRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class RappelService {
    private static final Logger log = LoggerFactory.getLogger(RappelService.class);

    private final RappelVaccinRepository repository;
    private final ProprietaireClient proprietaires;

    @Value("${medicarnet.rappel.delai-jours:30}")
    private int delaiJours;

    public RappelService(RappelVaccinRepository repository, ProprietaireClient proprietaires) {
        this.repository = repository;
        this.proprietaires = proprietaires;
    }

    public void programmer(VaccinEffectue evt) {
        if (evt.prochaineEcheance() == null) {
            return;
        }
        String id = evt.idEvenement() != null ? evt.idEvenement()
                : evt.animalId() + "-" + evt.vaccin() + "-" + evt.dateVaccination();
        if (repository.existsByIdEvenement(id)) {
            log.info("Evenement {} deja traite", id);
            return;
        }
        RappelVaccin rappel = new RappelVaccin();
        rappel.setIdEvenement(id);
        rappel.setAnimalId(evt.animalId());
        rappel.setProprietaireId(evt.proprietaireId());
        rappel.setVaccin(evt.vaccin());
        rappel.setDateEcheance(evt.prochaineEcheance());
        rappel.setDateEnvoi(evt.prochaineEcheance().minusDays(delaiJours));
        repository.save(rappel);
        log.info("Rappel programme : {} pour l'animal {}", evt.vaccin(), evt.animalId());
    }

    public List<RappelVaccin> duProprietaire(Long proprietaireId) {
        return repository.findByProprietaireId(proprietaireId);
    }

    /** Envoie (simule par un log) les rappels arrives a leur date. */
    @Scheduled(fixedDelayString = "${medicarnet.rappel.intervalle-ms:60000}")
    public void envoyer() {
        for (RappelVaccin r : repository.findByStatutAndDateEnvoiLessThanEqual(
                StatutRappel.PROGRAMME, LocalDate.now())) {
            try {
                var p = proprietaires.getProprietaire(r.getProprietaireId());
                if (p == null) {
                    continue;   // service indisponible : on reessaiera
                }
                log.info("NOTIFICATION {} a {} : rappel du vaccin {} avant le {}",
                        p.preferenceNotification(), p.email(), r.getVaccin(), r.getDateEcheance());
                r.setStatut(StatutRappel.ENVOYE);
                repository.save(r);
            } catch (ApiException e) {
                log.warn("Rappel {} : {}", r.getId(), e.getMessage());
            }
        }
    }
}
