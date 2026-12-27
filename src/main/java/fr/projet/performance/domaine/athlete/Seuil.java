package fr.projet.performance.domaine.athlete;

import fr.projet.performance.domaine.RegleMetierException;
import fr.projet.performance.domaine.metrique.TypeMetrique;
import fr.projet.performance.domaine.seance.Mesure;

import java.util.Objects;

/** Value object : plage autorisée [min, max] pour un type de métrique. */
public record Seuil(TypeMetrique type, double min, double max) {
    public Seuil {
        Objects.requireNonNull(type, "type obligatoire");
        if (min >= max) {                                                        // R8
            throw new RegleMetierException("Le minimum doit être strictement inférieur au maximum");
        }
    }

    /** R11 : une mesure du même type en dessous du min ou au-dessus du max. */
    public boolean estDepassePar(Mesure mesure) {
        return mesure.type() == type && (mesure.valeur() < min || mesure.valeur() > max);
    }
}
