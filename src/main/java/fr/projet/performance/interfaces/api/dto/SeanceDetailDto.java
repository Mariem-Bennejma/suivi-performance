package fr.projet.performance.interfaces.api.dto;

import java.util.List;

public record SeanceDetailDto(SeanceDto seance, List<MesureDto> mesures) { }
