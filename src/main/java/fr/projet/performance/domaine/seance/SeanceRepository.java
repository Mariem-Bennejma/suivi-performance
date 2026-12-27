package fr.projet.performance.domaine.seance;

import fr.projet.performance.domaine.athlete.AthleteId;

import java.util.List;
import java.util.Optional;

/** Port du domaine : l'implémentation MySQL est dans l'infrastructure. */
public interface SeanceRepository {
    void sauvegarder(Seance seance);
    Optional<Seance> trouverParId(SeanceId id);
    Optional<Seance> trouverEnCours(AthleteId athleteId);
    List<Seance> trouverToutesEnCours();
    /** Séances terminées, de la plus récente à la plus ancienne. */
    List<Seance> trouverTermineesDe(AthleteId athleteId);
}
