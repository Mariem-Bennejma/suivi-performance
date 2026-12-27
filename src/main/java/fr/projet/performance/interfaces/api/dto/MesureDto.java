package fr.projet.performance.interfaces.api.dto;

import fr.projet.performance.domaine.metrique.TypeMetrique;

import java.time.Instant;

public record MesureDto(TypeMetrique type, double valeur, String unite, Instant instant) { }
