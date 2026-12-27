package fr.projet.performance.application.statistiques;

/** Totaux et records d'un athlète, calculés directement en SQL (vue vue_statistiques_athlete). */
public record StatistiquesAthlete(
        String athleteId,
        String nom,
        long nombreSeances,
        double distanceCumuleeKm,
        double recordDistanceKm,
        double recordVitesseKmH,
        double vitesseMoyenneKmH,
        double meilleureFcMoyenne,
        long dureeTotaleMinutes,
        long alertesNonLues) {
}
