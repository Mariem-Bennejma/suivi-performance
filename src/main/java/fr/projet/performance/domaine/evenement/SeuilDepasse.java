package fr.projet.performance.domaine.evenement;

import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.athlete.Seuil;
import fr.projet.performance.domaine.seance.Mesure;
import fr.projet.performance.domaine.seance.SeanceId;

public record SeuilDepasse(SeanceId seanceId, AthleteId athleteId, Mesure mesure, Seuil seuil) implements EvenementDomaine { }
