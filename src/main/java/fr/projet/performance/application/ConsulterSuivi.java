package fr.projet.performance.application;

import fr.projet.performance.domaine.IntrouvableException;
import fr.projet.performance.domaine.RegleMetierException;
import fr.projet.performance.domaine.alerte.Alerte;
import fr.projet.performance.domaine.alerte.AlerteRepository;
import fr.projet.performance.domaine.athlete.Athlete;
import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.athlete.AthleteRepository;
import fr.projet.performance.domaine.entraineur.Entraineur;
import fr.projet.performance.domaine.entraineur.EntraineurId;
import fr.projet.performance.domaine.entraineur.EntraineurRepository;
import fr.projet.performance.domaine.progression.AnalyseurDeProgression;
import fr.projet.performance.domaine.progression.LigneProgression;
import fr.projet.performance.domaine.seance.BilanDeSeance;
import fr.projet.performance.domaine.seance.Seance;
import fr.projet.performance.domaine.seance.SeanceId;
import fr.projet.performance.domaine.seance.SeanceRepository;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Cas d'utilisation de consultation (lecture seule) :
 * UC3 bilan, UC4/UC8 progression, UC5 objectifs, UC6 alertes, UC7 historique.
 * Historique et Progression ne sont pas stockés : ils sont calculés à la demande.
 */
@Transactional(readOnly = true)
public class ConsulterSuivi {

    private final AthleteRepository athletes;
    private final EntraineurRepository entraineurs;
    private final SeanceRepository seances;
    private final AlerteRepository alertes;
    private final AnalyseurDeProgression analyseur = new AnalyseurDeProgression();

    public ConsulterSuivi(AthleteRepository athletes, EntraineurRepository entraineurs,
                          SeanceRepository seances, AlerteRepository alertes) {
        this.athletes = athletes;
        this.entraineurs = entraineurs;
        this.seances = seances;
        this.alertes = alertes;
    }

    public List<Entraineur> entraineurs() { return entraineurs.trouverTous(); }

    public List<Athlete> athletes() { return athletes.trouverTous(); }

    public Athlete athlete(AthleteId id) {
        return athletes.trouverParId(id).orElseThrow(() -> new IntrouvableException("Athlète introuvable"));
    }

    public Entraineur entraineur(EntraineurId id) {
        return entraineurs.trouverParId(id).orElseThrow(() -> new IntrouvableException("Entraîneur introuvable"));
    }

    public List<Athlete> athletesDe(EntraineurId entraineurId) {
        return athletes.trouverParEntraineur(entraineurId);
    }

    /** R12 : un entraîneur ne consulte que ses propres athlètes. */
    public Athlete athleteSuiviPar(EntraineurId entraineurId, AthleteId athleteId) {
        Athlete athlete = athlete(athleteId);
        if (!athlete.estSuiviPar(entraineurId)) {
            throw new RegleMetierException("Cet athlète n'est pas suivi par cet entraîneur");
        }
        return athlete;
    }

    public Optional<Seance> seanceEnCours(AthleteId athleteId) { return seances.trouverEnCours(athleteId); }

    /** UC7 – Historique : séances terminées, la plus récente d'abord. */
    public List<Seance> historique(AthleteId athleteId) { return seances.trouverTermineesDe(athleteId); }

    /** UC3 – Bilan d'une séance. R12 : seulement si elle appartient à l'athlète. */
    public Seance seance(SeanceId seanceId, AthleteId athleteId) {
        Seance seance = seances.trouverParId(seanceId)
                .orElseThrow(() -> new IntrouvableException("Séance introuvable"));
        if (!seance.appartientA(athleteId)) {
            throw new RegleMetierException("Cette séance n'appartient pas à cet athlète");
        }
        return seance;
    }

    /** UC4 / UC8 – Progression vers chaque objectif. */
    public List<LigneProgression> progression(AthleteId athleteId) {
        Athlete athlete = athlete(athleteId);
        List<BilanDeSeance> bilans = historique(athleteId).stream()
                .flatMap(s -> s.bilan().stream())
                .toList();
        return analyseur.analyser(athlete.objectifs(), bilans);
    }

    /** UC6 – Alertes. */
    public List<Alerte> alertes(AthleteId athleteId) { return alertes.trouverDe(athleteId); }

    public List<Alerte> alertesNonLues(AthleteId athleteId) {
        return alertes.trouverDe(athleteId).stream().filter(a -> !a.estLue()).toList();
    }

    public long nombreAlertesNonLues(AthleteId athleteId) { return alertes.compterNonLuesDe(athleteId); }
}
