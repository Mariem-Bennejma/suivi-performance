package fr.projet.performance.interfaces.api.dto;

public record AthleteResumeDto(String id, String nom, int nombreSeances, boolean enSeance, long alertesNonLues) { }
