package fr.projet.performance.domaine.evenement;

import java.util.List;

/** Port : diffuse les événements du domaine (implémenté avec Spring dans l'infrastructure). */
public interface PublieurEvenements {
    void publier(EvenementDomaine evenement);

    default void publierTous(List<EvenementDomaine> evenements) {
        evenements.forEach(this::publier);
    }
}
