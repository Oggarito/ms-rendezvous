package org.medicarnet.msrendezvous.repository;

import org.medicarnet.msrendezvous.entity.ListeAttente;
import org.medicarnet.msrendezvous.entity.StatutListeAttente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface ListeAttenteRepository extends JpaRepository<ListeAttente, Long> {
    List<ListeAttente> findByVeterinaireIdAndDateSouhaiteeAndStatutOrderByDateInscription(
            Long veterinaireId, LocalDate date, StatutListeAttente statut);

    List<ListeAttente> findByVeterinaireIdAndDateSouhaiteeOrderByDateInscription(
            Long veterinaireId, LocalDate date);

    boolean existsByAnimalIdAndVeterinaireIdAndDateSouhaiteeAndStatut(
            Long animalId, Long veterinaireId, LocalDate date, StatutListeAttente statut);
}
