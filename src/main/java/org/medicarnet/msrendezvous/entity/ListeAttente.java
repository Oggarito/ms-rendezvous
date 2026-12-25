package org.medicarnet.msrendezvous.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter @Setter @NoArgsConstructor
public class ListeAttente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long animalId;
    private Long proprietaireId;
    private Long veterinaireId;
    private LocalDate dateSouhaitee;
    private String motif;
    private LocalDateTime dateInscription = LocalDateTime.now();
    @Enumerated(EnumType.STRING)
    private StatutListeAttente statut = StatutListeAttente.EN_ATTENTE;
}