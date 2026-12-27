package fr.projet.performance.interfaces.api.dto;

import java.util.List;

public record AthleteDto(String id, String nom, String entraineurId,
                         List<SeuilDto> seuils, List<ObjectifDto> objectifs) { }
