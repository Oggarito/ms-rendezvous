package org.medicarnet.msrendezvous.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record DisponibilitesDto(Long veterinaireId, LocalDate date, int dureeCreneauMinutes,
        List<Creneau> creneaux, String message) {
    public record Creneau(LocalDateTime debut, LocalDateTime fin) { }
}
