package fr.projet.performance.interfaces.api.dto;

import fr.projet.performance.domaine.metrique.TypeMetrique;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

/** Ce qu'envoie le capteur. « instant » est facultatif : par défaut, l'heure de réception. */
public record MesureRequete(
        @NotNull(message = "Le type de métrique est obligatoire") TypeMetrique type,
        @NotNull(message = "La valeur est obligatoire") Double valeur,
        Instant instant) {
}
