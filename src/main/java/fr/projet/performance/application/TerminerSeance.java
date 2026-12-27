package fr.projet.performance.application;

import fr.projet.performance.domaine.IntrouvableException;
import fr.projet.performance.domaine.RegleMetierException;
import fr.projet.performance.domaine.athlete.Athlete;
import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.athlete.AthleteRepository;
import fr.projet.performance.domaine.evenement.ObjectifAtteint;
import fr.projet.performance.domaine.evenement.PublieurEvenements;
import fr.projet.performance.domaine.progression.AnalyseurDeProgression;
import fr.projet.performance.domaine.progression.LigneProgression;
import fr.projet.performance.domaine.seance.BilanDeSeance;
import fr.projet.performance.domaine.seance.Seance;
import fr.projet.performance.domaine.seance.SeanceId;
import fr.projet.performance.domaine.seance.SeanceRepository;

import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** UC2 – Terminer une séance, <<include>> UC14 – Calculer le bilan. Met ensuite à jour les objectifs atteints. */
@Transactional   // sur la classe : les deux méthodes executer() sont transactionnelles
public class TerminerSeance {

    private final SeanceRepository seances;
    private final AthleteRepository athletes;
    private final PublieurEvenements publieur;
    private final Clock horloge;
    private final AnalyseurDeProgression analyseur = new AnalyseurDeProgression();

    public TerminerSeance(SeanceRepository seances, AthleteRepository athletes,
                          PublieurEvenements publieur, Clock horloge) {
        this.seances = seances;
        this.athletes = athletes;
        this.publieur = publieur;
        this.horloge = horloge;
    }

    public BilanDeSeance executer(SeanceId seanceId, AthleteId demandeur) {
        return executer(seanceId, demandeur, horloge.instant());
    }

    /** Version avec l'instant de fin explicite (utile pour les tests et les données de démonstration). */
    public BilanDeSeance executer(SeanceId seanceId, AthleteId demandeur, Instant fin) {
        Seance seance = seances.trouverParId(seanceId)
                .orElseThrow(() -> new IntrouvableException("Séance introuvable"));
        if (!seance.appartientA(demandeur)) {                                    // R12
            throw new RegleMetierException("Cette séance n'appartient pas à cet athlète");
        }
        seance.terminer(fin);                                                    // R6, R7
        seances.sauvegarder(seance);
        publieur.publierTous(seance.extraireEvenements());

        mettreAJourObjectifs(seance.athleteId());
        return seance.bilan().orElseThrow();
    }

    private void mettreAJourObjectifs(AthleteId athleteId) {
        Optional<Athlete> trouve = athletes.trouverParId(athleteId);
        if (trouve.isEmpty()) return;
        Athlete athlete = trouve.get();
        List<BilanDeSeance> historique = seances.trouverTermineesDe(athleteId).stream()
                .flatMap(s -> s.bilan().stream())
                .toList();
        boolean modifie = false;
        for (LigneProgression ligne : analyseur.analyser(athlete.objectifs(), historique)) {
            if (ligne.atteint() && athlete.marquerObjectifAtteint(ligne.objectif().id())) {
                modifie = true;
                publieur.publier(new ObjectifAtteint(athleteId, ligne.objectif().id(),
                        ligne.objectif().type(), ligne.objectif().valeurCible()));
            }
        }
        if (modifie) athletes.sauvegarder(athlete);
    }
}
