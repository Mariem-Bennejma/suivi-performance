package fr.projet.performance.domaine.evenement;

import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.athlete.ObjectifId;
import fr.projet.performance.domaine.metrique.TypeMetrique;

public record ObjectifAtteint(AthleteId athleteId, ObjectifId objectifId, TypeMetrique type, double valeurCible)
        implements EvenementDomaine { }
