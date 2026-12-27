package fr.projet.performance.domaine.athlete;

import fr.projet.performance.domaine.entraineur.EntraineurId;

import java.util.List;
import java.util.Optional;

public interface AthleteRepository {
    void sauvegarder(Athlete athlete);
    Optional<Athlete> trouverParId(AthleteId id);
    List<Athlete> trouverParEntraineur(EntraineurId entraineurId);
    List<Athlete> trouverTous();
}
