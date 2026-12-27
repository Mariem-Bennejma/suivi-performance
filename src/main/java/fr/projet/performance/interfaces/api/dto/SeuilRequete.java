package fr.projet.performance.interfaces.api.dto;

import jakarta.validation.constraints.NotNull;

/** Le type de métrique est dans l'URL : PUT .../seuils/{type}. La règle min < max est vérifiée par le domaine. */
public record SeuilRequete(
        @NotNull(message = "Le minimum est obligatoire") Double min,
        @NotNull(message = "Le maximum est obligatoire") Double max) {
}
