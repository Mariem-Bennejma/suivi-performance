package fr.projet.performance.domaine.alerte;

import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.athlete.Seuil;
import fr.projet.performance.domaine.seance.Mesure;
import fr.projet.performance.domaine.seance.SeanceId;

import java.util.Objects;

/** Racine de l'agrégat Alerte : générée quand une mesure sort d'un seuil. */
public final class Alerte {

    private final AlerteId id;
    private final AthleteId athleteId;
    private final SeanceId seanceId;
    private final Mesure mesure;
    private final Seuil seuil;
    private boolean lue;

    private Alerte(AlerteId id, AthleteId athleteId, SeanceId seanceId, Mesure mesure, Seuil seuil, boolean lue) {
        this.id = Objects.requireNonNull(id);
        this.athleteId = Objects.requireNonNull(athleteId);
        this.seanceId = Objects.requireNonNull(seanceId);
        this.mesure = Objects.requireNonNull(mesure);
        this.seuil = Objects.requireNonNull(seuil);
        this.lue = lue;
    }

    /** Générer une alerte (UC13). */
    public static Alerte generer(AthleteId athleteId, SeanceId seanceId, Mesure mesure, Seuil seuil) {
        return new Alerte(AlerteId.nouveau(), athleteId, seanceId, mesure, seuil, false);
    }

    public static Alerte reconstituer(AlerteId id, AthleteId athleteId, SeanceId seanceId,
                                      Mesure mesure, Seuil seuil, boolean lue) {
        return new Alerte(id, athleteId, seanceId, mesure, seuil, lue);
    }

    /** Une alerte lue ne redevient jamais non lue. */
    public void marquerCommeLue() { this.lue = true; }

    public boolean concerne(AthleteId autre) { return athleteId.equals(autre); }

    public AlerteId id() { return id; }
    public AthleteId athleteId() { return athleteId; }
    public SeanceId seanceId() { return seanceId; }
    public Mesure mesure() { return mesure; }
    public Seuil seuil() { return seuil; }
    public boolean estLue() { return lue; }
}
