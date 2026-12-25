package org.medicarnet.msrendezvous.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record RendezVousRequest(
        @NotNull Long animalId,
        @NotNull Long proprietaireId,
        @NotNull Long veterinaireId,
        @NotNull @Future LocalDateTime dateHeure,
        @NotBlank String motif) { }
