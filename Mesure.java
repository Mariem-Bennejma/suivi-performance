package fr.projet.performance.domaine.seance;

import fr.projet.performance.domaine.RegleMetierException;
import fr.projet.performance.domaine.metrique.TypeMetrique;
import fr.projet.performance.domaine.metrique.Unite;

import java.time.Instant;
import java.util.Objects;

/** Value object : une valeur d'un type de métrique relevée à un instant donné. */
public record Mesure(TypeMetrique type, double valeur, Instant instant) {
    public Mesure {
        Objects.requireNonNull(type, "type obligatoire");
        Objects.requireNonNull(instant, "instant obligatoire");
        if (!type.estPlausible(valeur)) {                                         // R4
            throw new RegleMetierException("Valeur non plausible pour " + type.libelle() + " : " + valeur);
        }
    }

    public Unite unite() { return type.unite(); }                                // R5
}
