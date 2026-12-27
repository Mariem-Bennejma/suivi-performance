package fr.projet.performance.infrastructure.persistance;

import fr.projet.performance.application.statistiques.LectureStatistiques;
import fr.projet.performance.application.statistiques.StatistiqueSemaine;
import fr.projet.performance.application.statistiques.StatistiquesAthlete;
import fr.projet.performance.domaine.athlete.AthleteId;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Statistiques écrites en SQL pur avec JdbcTemplate :
 * agrégations (COUNT, SUM, AVG, MAX, MIN), GROUP BY, vue SQL et requête paramétrée (« ? »).
 */
@Repository
public class LectureStatistiquesMySql implements LectureStatistiques {

    private static final String SQL_STATISTIQUES = """
            SELECT athlete_id, nom, nombre_seances, distance_cumulee_km, record_distance_km,
                   record_vitesse_kmh, vitesse_moyenne_kmh, meilleure_fc_moyenne,
                   duree_totale_minutes, alertes_non_lues
            FROM vue_statistiques_athlete
            WHERE athlete_id = ?
            """;

    private static final String SQL_PAR_SEMAINE = """
            SELECT CONCAT(LEFT(YEARWEEK(s.debut, 3), 4), '-S', RIGHT(YEARWEEK(s.debut, 3), 2)) AS semaine,
                   COUNT(*)                               AS nombre_seances,
                   ROUND(SUM(s.distance_totale_km), 2)    AS distance_km,
                   ROUND(AVG(s.vitesse_moyenne_kmh), 2)   AS vitesse_moyenne_kmh,
                   ROUND(AVG(NULLIF(s.fc_moyenne, 0)), 0) AS fc_moyenne
            FROM seance s
            WHERE s.athlete_id = ? AND s.statut = 'TERMINEE'
            GROUP BY YEARWEEK(s.debut, 3)
            ORDER BY YEARWEEK(s.debut, 3)
            """;

    private final JdbcTemplate jdbc;

    public LectureStatistiquesMySql(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<StatistiquesAthlete> statistiques(AthleteId athleteId) {
        List<StatistiquesAthlete> lignes = jdbc.query(SQL_STATISTIQUES, (rs, i) -> new StatistiquesAthlete(
                rs.getString("athlete_id"),
                rs.getString("nom"),
                rs.getLong("nombre_seances"),
                rs.getDouble("distance_cumulee_km"),
                rs.getDouble("record_distance_km"),
                rs.getDouble("record_vitesse_kmh"),
                rs.getDouble("vitesse_moyenne_kmh"),
                rs.getDouble("meilleure_fc_moyenne"),
                rs.getLong("duree_totale_minutes"),
                rs.getLong("alertes_non_lues")), athleteId.toString());
        return lignes.stream().findFirst();
    }

    @Override
    public List<StatistiqueSemaine> parSemaine(AthleteId athleteId) {
        return jdbc.query(SQL_PAR_SEMAINE, (rs, i) -> new StatistiqueSemaine(
                rs.getString("semaine"),
                rs.getLong("nombre_seances"),
                rs.getDouble("distance_km"),
                rs.getDouble("vitesse_moyenne_kmh"),
                rs.getDouble("fc_moyenne")), athleteId.toString());
    }
}
