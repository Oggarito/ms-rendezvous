package org.medicarnet.msrendezvous.repository;

import org.medicarnet.msrendezvous.entity.RendezVous;
import org.medicarnet.msrendezvous.entity.StatutRendezVous;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {
    boolean existsByVeterinaireIdAndStatutNotAndDateHeureAfterAndDateHeureBefore(
            Long veterinaireId, StatutRendezVous statut, LocalDateTime apres, LocalDateTime avant);

    boolean existsByAnimalIdAndStatutNotAndDateHeureAfterAndDateHeureBefore(
            Long animalId, StatutRendezVous statut, LocalDateTime apres, LocalDateTime avant);

    List<RendezVous> findByVeterinaireIdAndDateHeureBetween(
            Long veterinaireId, LocalDateTime debut, LocalDateTime fin);

    List<RendezVous> findByStatut(StatutRendezVous statut);
}
