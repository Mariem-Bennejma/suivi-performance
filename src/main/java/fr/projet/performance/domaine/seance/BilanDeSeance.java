package fr.projet.performance.domaine.seance;

import fr.projet.performance.domaine.metrique.TypeMetrique;

/** Value object : synthèse d'une séance terminée. */
public record BilanDeSeance(double distanceTotaleKm, double vitesseMoyenneKmH,
                            double fcMoyenne, double fcMax) {

    /** Valeur du bilan qui sert à comparer avec un objectif de ce type. */
    public double valeurPour(TypeMetrique type) {
        return switch (type) {
            case DISTANCE -> distanceTotaleKm;
            case VITESSE -> vitesseMoyenneKmH;
            case FREQUENCE_CARDIAQUE -> fcMoyenne;
        };
    }
}
