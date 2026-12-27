package fr.projet.performance.interfaces.api.dto;

import java.util.List;

/** Tout ce dont l'entraîneur a besoin pour analyser un athlète (UC7 + UC8). */
public record AnalyseDto(AthleteDto athlete, SeanceDetailDto seanceEnCours, List<ProgressionDto> progression,
                         List<SeanceDto> historique, List<AlerteDto> alertesNonLues) { }
