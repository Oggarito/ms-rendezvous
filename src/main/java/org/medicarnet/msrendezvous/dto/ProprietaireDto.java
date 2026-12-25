package org.medicarnet.msrendezvous.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

public record ProprietaireDto(Long id, String nom, String prenom, String email, String telephone,
        @JsonAlias("preference_notification") String preferenceNotification,
        boolean actif) { }
