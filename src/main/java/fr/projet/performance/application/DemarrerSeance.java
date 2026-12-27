package fr.projet.performance.application;

import fr.projet.performance.domaine.IntrouvableException;
import fr.projet.performance.domaine.RegleMetierException;
import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.athlete.AthleteRepository;
import fr.projet.performance.domaine.evenement.PublieurEvenements;
import fr.projet.performance.domaine.seance.Seance;
import fr.projet.performance.domaine.seance.SeanceId;
import fr.projet.performance.domaine.seance.SeanceRepository;

import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

/** UC1 – Démarrer une séance (acteur : Athlète). */
public class DemarrerSeance {

    private final SeanceRepository seances;
    private final AthleteRepository athletes;
    private final PublieurEvenements publieur;
    private final Clock horloge;

    public DemarrerSeance(SeanceRepository seances, AthleteRepository athletes,
                          PublieurEvenements publieur, Clock horloge) {
        this.seances = seances;
        this.athletes = athletes;
        this.publieur = publieur;
        this.horloge = horloge;
    }

    @Transactional
    public SeanceId executer(AthleteId athleteId) {
        athletes.trouverParId(athleteId)
                .orElseThrow(() -> new IntrouvableException("Athlète introuvable"));
        if (seances.trouverEnCours(athleteId).isPresent()) {                     // R1
            throw new RegleMetierException("Une séance est déjà en cours pour cet athlète");
        }
        Seance seance = Seance.demarrer(athleteId, horloge.instant());
        seances.sauvegarder(seance);
        publieur.publierTous(seance.extraireEvenements());
        return seance.id();
    }
}
