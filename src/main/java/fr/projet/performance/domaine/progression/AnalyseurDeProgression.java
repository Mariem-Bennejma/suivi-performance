package fr.projet.performance.domaine.progression;

import fr.projet.performance.domaine.athlete.Objectif;
import fr.projet.performance.domaine.metrique.TypeMetrique;
import fr.projet.performance.domaine.seance.BilanDeSeance;

import java.util.List;
import java.util.OptionalDouble;

/** Service du domaine : compare l'historique des bilans aux objectifs (UC4, UC8). */
public final class AnalyseurDeProgression {

    public List<LigneProgression> analyser(List<Objectif> objectifs, List<BilanDeSeance> historique) {
        return objectifs.stream().map(objectif -> analyser(objectif, historique)).toList();
    }

    public LigneProgression analyser(Objectif objectif, List<BilanDeSeance> historique) {
        TypeMetrique type = objectif.type();
        double cible = objectif.valeurCible();

        var valeurs = historique.stream()
                .mapToDouble(bilan -> bilan.valeurPour(type))
                .filter(v -> v > 0);                     // 0 = pas de mesure de ce type pendant la séance
        OptionalDouble meilleure = type.plusGrandEstMieux() ? valeurs.max() : valeurs.min();

        if (meilleure.isEmpty()) {
            return new LigneProgression(objectif, 0, 0, objectif.estAtteint());
        }
        double m = meilleure.getAsDouble();
        double ratio = type.plusGrandEstMieux() ? m / cible : cible / m;
        int pourcentage = (int) Math.min(100, Math.round(ratio * 100));
        boolean atteint = objectif.estAtteint() || (type.plusGrandEstMieux() ? m >= cible : m <= cible);
        return new LigneProgression(objectif, m, pourcentage, atteint);
    }
}
