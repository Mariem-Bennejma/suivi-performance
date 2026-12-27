package fr.projet.performance.interfaces.api.dto;

import fr.projet.performance.domaine.seance.StatutSeance;

import java.time.Instant;

/** bilan vaut null tant que la séance est en cours. */
public record SeanceDto(String id, String athleteId, StatutSeance statut, Instant debut, Instant fin,
                        long dureeSecondes, int nombreMesures, BilanDto bilan) { }
