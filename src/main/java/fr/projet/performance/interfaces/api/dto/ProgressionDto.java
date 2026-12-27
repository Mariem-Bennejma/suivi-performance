package fr.projet.performance.interfaces.api.dto;

import fr.projet.performance.domaine.metrique.TypeMetrique;

import java.time.LocalDate;

/** meilleureValeur vaut null s'il n'y a encore aucune séance avec ce type de mesure. */
public record ProgressionDto(String objectifId, TypeMetrique type, String unite, double valeurCible,
                             LocalDate echeance, Double meilleureValeur, int pourcentage, boolean atteint) { }
