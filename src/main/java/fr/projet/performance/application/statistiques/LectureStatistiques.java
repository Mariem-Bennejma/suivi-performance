package fr.projet.performance.application.statistiques;

import fr.projet.performance.domaine.athlete.AthleteId;

import java.util.List;
import java.util.Optional;

/**
 * Port de lecture : les statistiques ne sont pas des objets du domaine,
 * ce sont des agrégations calculées par la base (approche CQRS « légère »).
 */
public interface LectureStatistiques {
    Optional<StatistiquesAthlete> statistiques(AthleteId athleteId);
    List<StatistiqueSemaine> parSemaine(AthleteId athleteId);
}
