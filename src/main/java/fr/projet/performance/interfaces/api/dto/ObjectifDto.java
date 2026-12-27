package fr.projet.performance.interfaces.api.dto;

import fr.projet.performance.domaine.metrique.TypeMetrique;

import java.time.LocalDate;

public record ObjectifDto(String id, TypeMetrique type, String unite, double valeurCible,
                          LocalDate echeance, boolean atteint) { }
