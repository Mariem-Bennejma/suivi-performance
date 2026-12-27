package fr.projet.performance.interfaces.api.dto;

import fr.projet.performance.domaine.metrique.TypeMetrique;

public record SeuilDto(TypeMetrique type, String unite, double min, double max) { }
