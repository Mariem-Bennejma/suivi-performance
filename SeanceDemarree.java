package fr.projet.performance.domaine.evenement;

import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.seance.SeanceId;

import java.time.Instant;

public record SeanceDemarree(SeanceId seanceId, AthleteId athleteId, Instant debut) implements EvenementDomaine { }
