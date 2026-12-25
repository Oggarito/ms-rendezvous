package org.medicarnet.msrendezvous.repository;

import org.medicarnet.msrendezvous.entity.RappelVaccin;
import org.medicarnet.msrendezvous.entity.StatutRappel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface RappelVaccinRepository extends JpaRepository<RappelVaccin, Long> {
    boolean existsByIdEvenement(String idEvenement);
    List<RappelVaccin> findByProprietaireId(Long proprietaireId);
    List<RappelVaccin> findByStatutAndDateEnvoiLessThanEqual(StatutRappel statut, LocalDate date);
}
