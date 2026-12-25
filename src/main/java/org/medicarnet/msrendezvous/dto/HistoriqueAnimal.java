package org.medicarnet.msrendezvous.dto;

import java.util.List;
import java.util.Map;

public record HistoriqueAnimal(Animal animal, List<Map<String, Object>> vaccinations,
        List<Map<String, Object>> consultations, List<Map<String, Object>> allergies) {
    public record Animal(Long id, String nom, String espece, Long proprietaireId, String statut) { }
}
