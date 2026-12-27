package fr.projet.performance.domaine.evenement;

import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.seance.Mesure;
import fr.projet.performance.domaine.seance.SeanceId;

public record MesureEnregistree(SeanceId seanceId, AthleteId athleteId, Mesure mesure) implements EvenementDomaine { }
