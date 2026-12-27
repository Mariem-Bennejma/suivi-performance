package fr.projet.performance.application.statistiques;

/** Résumé d'une semaine d'entraînement (GROUP BY semaine en SQL). */
public record StatistiqueSemaine(
        String semaine,
        long nombreSeances,
        double distanceKm,
        double vitesseMoyenneKmH,
        double fcMoyenne) {
}
