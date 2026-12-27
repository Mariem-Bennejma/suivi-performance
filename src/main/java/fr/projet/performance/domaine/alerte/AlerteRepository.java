package fr.projet.performance.domaine.alerte;

import fr.projet.performance.domaine.athlete.AthleteId;

import java.util.List;
import java.util.Optional;

public interface AlerteRepository {
    void sauvegarder(Alerte alerte);
    Optional<Alerte> trouverParId(AlerteId id);
    /** Alertes d'un athlète, de la plus récente à la plus ancienne. */
    List<Alerte> trouverDe(AthleteId athleteId);
    long compterNonLuesDe(AthleteId athleteId);
}
