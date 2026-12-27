package fr.projet.performance.infrastructure.persistance;

import fr.projet.performance.domaine.seance.StatutSeance;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/** Ligne de la table « seance ». Les colonnes du bilan restent NULL tant que la séance est en cours. */
@Entity
@Table(name = "seance")
public class SeanceJpa {
    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "athlete_id", nullable = false, length = 36)
    private String athleteId;

    @Column(name = "debut", nullable = false)
    private Instant debut;

    @Column(name = "fin")
    private Instant fin;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutSeance statut;

    @Column(name = "distance_totale_km")
    private Double distanceTotaleKm;

    @Column(name = "vitesse_moyenne_kmh")
    private Double vitesseMoyenneKmH;

    @Column(name = "fc_moyenne")
    private Double fcMoyenne;

    @Column(name = "fc_max")
    private Double fcMax;

    protected SeanceJpa() { }

    public SeanceJpa(String id, String athleteId, Instant debut, Instant fin, StatutSeance statut,
                     Double distanceTotaleKm, Double vitesseMoyenneKmH, Double fcMoyenne, Double fcMax) {
        this.id = id;
        this.athleteId = athleteId;
        this.debut = debut;
        this.fin = fin;
        this.statut = statut;
        this.distanceTotaleKm = distanceTotaleKm;
        this.vitesseMoyenneKmH = vitesseMoyenneKmH;
        this.fcMoyenne = fcMoyenne;
        this.fcMax = fcMax;
    }

    public String getId() { return id; }
    public String getAthleteId() { return athleteId; }
    public Instant getDebut() { return debut; }
    public Instant getFin() { return fin; }
    public StatutSeance getStatut() { return statut; }
    public Double getDistanceTotaleKm() { return distanceTotaleKm; }
    public Double getVitesseMoyenneKmH() { return vitesseMoyenneKmH; }
    public Double getFcMoyenne() { return fcMoyenne; }
    public Double getFcMax() { return fcMax; }
}
