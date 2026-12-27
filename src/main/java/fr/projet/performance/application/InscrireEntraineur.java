package fr.projet.performance.application;

import fr.projet.performance.domaine.entraineur.Entraineur;
import fr.projet.performance.domaine.entraineur.EntraineurRepository;
import org.springframework.transaction.annotation.Transactional;

/** Inscrire un entraîneur (cas d'utilisation de mise en place). */
public class InscrireEntraineur {

    private final EntraineurRepository entraineurs;

    public InscrireEntraineur(EntraineurRepository entraineurs) {
        this.entraineurs = entraineurs;
    }

    @Transactional
    public Entraineur executer(String nom) {
        Entraineur entraineur = Entraineur.inscrire(nom);
        entraineurs.sauvegarder(entraineur);
        return entraineur;
    }
}
