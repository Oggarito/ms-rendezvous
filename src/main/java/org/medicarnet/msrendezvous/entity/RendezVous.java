package org.medicarnet.msrendezvous.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter @Setter @NoArgsConstructor
public class RendezVous {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long animalId;
    private Long proprietaireId;
    private Long veterinaireId;
    private LocalDateTime dateHeure;
    private int duree;              // minutes
    private String motif;
    @Enumerated(EnumType.STRING)
    private StatutRendezVous statut;
    private boolean annulationTardive;
    private String avertissement;   // ex: historique indisponible
}
