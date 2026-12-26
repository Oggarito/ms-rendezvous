package org.medicarnet.msrendezvous.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ListeAttenteRequest(
        @NotNull Long animalId,
        @NotNull Long proprietaireId,
        @NotNull Long veterinaireId,
        @NotNull @FutureOrPresent LocalDate dateSouhaitee,
        @NotBlank String motif) { }
