package fr.projet.performance.domaine.progression;

import fr.projet.performance.domaine.athlete.Objectif;

/**
 * Progression vers un objectif.
 * meilleureValeur vaut 0 quand aucune séance ne donne encore de valeur pour ce type.
 */
public record LigneProgression(Objectif objectif, double meilleureValeur, int pourcentage, boolean atteint) {
    public boolean aDesDonnees() { return meilleureValeur > 0; }
}
