package org.medicarnet.msrendezvous.events;

import java.time.LocalDate;

public record VaccinEffectue(String idEvenement, Long animalId, Long proprietaireId, String vaccin,
        LocalDate dateVaccination, LocalDate prochaineEcheance, Long veterinaireId) { }
