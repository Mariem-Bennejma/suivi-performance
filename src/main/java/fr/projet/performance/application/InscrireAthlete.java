package fr.projet.performance.application;

import fr.projet.performance.domaine.IntrouvableException;
import fr.projet.performance.domaine.athlete.Athlete;
import fr.projet.performance.domaine.athlete.AthleteRepository;
import fr.projet.performance.domaine.entraineur.EntraineurId;
import fr.projet.performance.domaine.entraineur.EntraineurRepository;
import org.springframework.transaction.annotation.Transactional;

/** Inscrire un athlète auprès de son entraîneur référent. */
public class InscrireAthlete {

    private final AthleteRepository athletes;
    private final EntraineurRepository entraineurs;

    public InscrireAthlete(AthleteRepository athletes, EntraineurRepository entraineurs) {
        this.athletes = athletes;
        this.entraineurs = entraineurs;
    }

    @Transactional
    public Athlete executer(String nom, EntraineurId entraineurId) {
        entraineurs.trouverParId(entraineurId)
                .orElseThrow(() -> new IntrouvableException("Entraîneur introuvable"));
        Athlete athlete = Athlete.inscrire(nom, entraineurId);
        athletes.sauvegarder(athlete);
        return athlete;
    }
}
