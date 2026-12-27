package fr.projet.performance.domaine.seance;

import fr.projet.performance.domaine.metrique.TypeMetrique;

import java.time.Duration;
import java.util.DoubleSummaryStatistics;
import java.util.List;

/** Service du domaine : calcule le bilan d'une séance (R7). */
public final class CalculateurDeBilan {

    private CalculateurDeBilan() { }

    public static BilanDeSeance calculer(List<Mesure> mesures, Duration duree) {
        // La distance envoyée par le capteur est cumulée : la plus grande valeur est la distance totale.
        double distance = mesures.stream()
                .filter(m -> m.type() == TypeMetrique.DISTANCE)
                .mapToDouble(Mesure::valeur)
                .max().orElse(0);

        // Vitesse moyenne = distance / durée (et non la moyenne des vitesses instantanées).
        double heures = duree.toMillis() / 3_600_000.0;
        double vitesse = heures > 0 ? distance / heures : 0;

        DoubleSummaryStatistics fc = mesures.stream()
                .filter(m -> m.type() == TypeMetrique.FREQUENCE_CARDIAQUE)
                .mapToDouble(Mesure::valeur)
                .summaryStatistics();
        double fcMoyenne = fc.getCount() > 0 ? fc.getAverage() : 0;
        double fcMax = fc.getCount() > 0 ? fc.getMax() : 0;

        return new BilanDeSeance(distance, vitesse, fcMoyenne, fcMax);
    }
}
