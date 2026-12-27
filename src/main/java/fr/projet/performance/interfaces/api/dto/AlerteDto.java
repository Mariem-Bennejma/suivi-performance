package fr.projet.performance.interfaces.api.dto;

import fr.projet.performance.domaine.metrique.TypeMetrique;

import java.time.Instant;

public record AlerteDto(String id, String seanceId, TypeMetrique type, double valeur, String unite,
                        double seuilMin, double seuilMax, Instant instant, boolean lue, String message) { }
