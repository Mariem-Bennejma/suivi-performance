package fr.projet.performance.interfaces.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record NouvelAthleteRequete(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "100 caractères maximum")
        String nom,
        @NotNull(message = "L'entraîneur référent est obligatoire")
        UUID entraineurId) {
}
