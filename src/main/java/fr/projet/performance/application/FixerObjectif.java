package fr.projet.performance.application;

import fr.projet.performance.domaine.IntrouvableException;
import fr.projet.performance.domaine.athlete.Athlete;
import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.athlete.AthleteRepository;
import fr.projet.performance.domaine.athlete.Objectif;
import fr.projet.performance.domaine.entraineur.EntraineurId;
import fr.projet.performance.domaine.metrique.TypeMetrique;

import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

/** UC9 – Définir un objectif (acteur : Entraîneur). */
public class FixerObjectif {

    private final AthleteRepository athletes;
    private final Clock horloge;

    public FixerObjectif(AthleteRepository athletes, Clock horloge) {
        this.athletes = athletes;
        this.horloge = horloge;
    }

    @Transactional
    public void executer(EntraineurId entraineur, AthleteId athleteId, TypeMetrique type,
                         double valeurCible, LocalDate echeance) {
        Athlete athlete = athletes.trouverParId(athleteId)
                .orElseThrow(() -> new IntrouvableException("Athlète introuvable"));
        Objectif objectif = Objectif.fixer(type, valeurCible, echeance, LocalDate.now(horloge)); // R10
        athlete.fixerObjectif(entraineur, objectif);                              // R9
        athletes.sauvegarder(athlete);
    }
}
