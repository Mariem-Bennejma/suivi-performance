package fr.projet.performance.domaine.seance;

import fr.projet.performance.domaine.RegleMetierException;
import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.evenement.EvenementDomaine;
import fr.projet.performance.domaine.evenement.MesureEnregistree;
import fr.projet.performance.domaine.evenement.SeanceDemarree;
import fr.projet.performance.domaine.evenement.SeanceTerminee;
import fr.projet.performance.domaine.metrique.TypeMetrique;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Racine de l'agrégat Séance.
 * Toutes les modifications passent par elle : elle protège R2, R3, R6 et R7.
 */
public final class Seance {

    private final SeanceId id;
    private final AthleteId athleteId;
    private final Instant debut;
    private Instant fin;
    private StatutSeance statut;
    private final List<Mesure> mesures = new ArrayList<>();
    private BilanDeSeance bilan;
    private final List<EvenementDomaine> evenements = new ArrayList<>();

    private Seance(SeanceId id, AthleteId athleteId, Instant debut) {
        this.id = Objects.requireNonNull(id);
        this.athleteId = Objects.requireNonNull(athleteId);
        this.debut = Objects.requireNonNull(debut);
        this.statut = StatutSeance.EN_COURS;
    }

    /** Démarrer une séance (UC1). */
    public static Seance demarrer(AthleteId athleteId, Instant debut) {
        Seance seance = new Seance(SeanceId.nouveau(), athleteId, debut);
        seance.evenements.add(new SeanceDemarree(seance.id, athleteId, debut));
        return seance;
    }

    /** Recrée une séance lue en base, sans rejouer les règles ni les événements. */
    public static Seance reconstituer(SeanceId id, AthleteId athleteId, Instant debut, Instant fin,
                                      StatutSeance statut, List<Mesure> mesures, BilanDeSeance bilan) {
        Seance seance = new Seance(id, athleteId, debut);
        seance.fin = fin;
        seance.statut = statut;
        seance.mesures.addAll(mesures);
        seance.bilan = bilan;
        return seance;
    }

    /** Enregistrer une mesure (UC11). */
    public void enregistrer(Mesure mesure) {
        Objects.requireNonNull(mesure);
        if (statut != StatutSeance.EN_COURS) {                                   // R2
            throw new RegleMetierException("La séance n'est pas en cours : mesure refusée");
        }
        if (mesure.instant().isBefore(debut)) {                                  // R3
            throw new RegleMetierException("La mesure est antérieure au début de la séance");
        }
        mesures.add(mesure);
        evenements.add(new MesureEnregistree(id, athleteId, mesure));
    }

    /** Terminer une séance (UC2), qui inclut le calcul du bilan (UC14). */
    public void terminer(Instant instantFin) {
        Objects.requireNonNull(instantFin);
        if (statut != StatutSeance.EN_COURS) {
            throw new RegleMetierException("La séance est déjà terminée");
        }
        if (!instantFin.isAfter(debut)) {                                         // R6
            throw new RegleMetierException("La fin doit être après le début de la séance");
        }
        this.fin = instantFin;
        this.statut = StatutSeance.TERMINEE;
        this.bilan = CalculateurDeBilan.calculer(mesures, Duration.between(debut, instantFin)); // R7
        evenements.add(new SeanceTerminee(id, athleteId, bilan));
    }

    public boolean appartientA(AthleteId autre) { return athleteId.equals(autre); }
    public boolean estEnCours() { return statut == StatutSeance.EN_COURS; }

    public Optional<Mesure> derniereMesure(TypeMetrique type) {
        for (int i = mesures.size() - 1; i >= 0; i--) {
            if (mesures.get(i).type() == type) return Optional.of(mesures.get(i));
        }
        return Optional.empty();
    }

    public Duration duree(Instant maintenant) {
        return Duration.between(debut, fin != null ? fin : maintenant);
    }

    public SeanceId id() { return id; }
    public AthleteId athleteId() { return athleteId; }
    public Instant debut() { return debut; }
    public Optional<Instant> fin() { return Optional.ofNullable(fin); }
    public StatutSeance statut() { return statut; }
    public Optional<BilanDeSeance> bilan() { return Optional.ofNullable(bilan); }

    /** Copie : personne ne peut modifier la liste sans passer par enregistrer(). */
    public List<Mesure> mesures() { return List.copyOf(mesures); }

    /** Rend les événements produits depuis le dernier appel, puis les oublie. */
    public List<EvenementDomaine> extraireEvenements() {
        List<EvenementDomaine> copie = List.copyOf(evenements);
        evenements.clear();
        return copie;
    }
}
