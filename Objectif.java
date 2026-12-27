package fr.projet.performance.domaine.athlete;

import fr.projet.performance.domaine.RegleMetierException;
import fr.projet.performance.domaine.metrique.TypeMetrique;

import java.time.LocalDate;
import java.util.Objects;

/** Entité de l'agrégat Athlète : valeur cible à atteindre avant une échéance. */
public final class Objectif {

    private final ObjectifId id;
    private final TypeMetrique type;
    private final double valeurCible;
    private final LocalDate echeance;
    private boolean atteint;

    private Objectif(ObjectifId id, TypeMetrique type, double valeurCible, LocalDate echeance, boolean atteint) {
        this.id = Objects.requireNonNull(id);
        this.type = Objects.requireNonNull(type);
        this.valeurCible = valeurCible;
        this.echeance = Objects.requireNonNull(echeance);
        this.atteint = atteint;
    }

    public static Objectif fixer(TypeMetrique type, double valeurCible, LocalDate echeance, LocalDate aujourdhui) {
        Objects.requireNonNull(type, "type obligatoire");
        if (valeurCible <= 0 || !type.estPlausible(valeurCible)) {
            throw new RegleMetierException("Valeur cible non plausible pour " + type.libelle() + " : " + valeurCible);
        }
        if (echeance == null || !echeance.isAfter(aujourdhui)) {                 // R10
            throw new RegleMetierException("L'échéance d'un objectif doit être dans le futur");
        }
        return new Objectif(ObjectifId.nouveau(), type, valeurCible, echeance, false);
    }

    public static Objectif reconstituer(ObjectifId id, TypeMetrique type, double valeurCible,
                                        LocalDate echeance, boolean atteint) {
        return new Objectif(id, type, valeurCible, echeance, atteint);
    }

    void marquerAtteint() { this.atteint = true; }

    public ObjectifId id() { return id; }
    public TypeMetrique type() { return type; }
    public double valeurCible() { return valeurCible; }
    public LocalDate echeance() { return echeance; }
    public boolean estAtteint() { return atteint; }
}
