package fr.projet.performance.domaine.evenement;

import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.seance.BilanDeSeance;
import fr.projet.performance.domaine.seance.SeanceId;

public record SeanceTerminee(SeanceId seanceId, AthleteId athleteId, BilanDeSeance bilan) implements EvenementDomaine { }
