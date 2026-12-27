package fr.projet.performance.domaine.entraineur;

import java.util.List;
import java.util.Optional;

public interface EntraineurRepository {
    void sauvegarder(Entraineur entraineur);
    Optional<Entraineur> trouverParId(EntraineurId id);
    List<Entraineur> trouverTous();
}
