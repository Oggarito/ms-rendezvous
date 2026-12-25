package org.medicarnet.msrendezvous.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Getter @Setter @NoArgsConstructor
public class RappelVaccin {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long animalId;
    private Long proprietaireId;
    private String vaccin;
    private LocalDate dateEcheance;
    private LocalDate dateEnvoi;
    @Enumerated(EnumType.STRING)
    private StatutRappel statut = StatutRappel.PROGRAMME;
    @Column(unique = true, nullable = false)   // idempotence Kafka
    private String idEvenement;
}
