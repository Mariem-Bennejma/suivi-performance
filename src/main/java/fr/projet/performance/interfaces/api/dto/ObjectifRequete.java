package fr.projet.performance.interfaces.api.dto;

import fr.projet.performance.domaine.metrique.TypeMetrique;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

/** La règle « échéance dans le futur » (R10) est vérifiée par le domaine, pas ici. */
public record ObjectifRequete(
        @NotNull(message = "Le type de métrique est obligatoire") TypeMetrique type,
        @NotNull(message = "La valeur cible est obligatoire") @Positive(message = "La valeur cible doit être positive") Double valeurCible,
        @NotNull(message = "L'échéance est obligatoire (format AAAA-MM-JJ)") LocalDate echeance) {
}
