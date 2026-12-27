package fr.projet.performance.infrastructure.persistance;

import fr.projet.performance.domaine.metrique.TypeMetrique;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "alerte")
public class AlerteJpa {
    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "athlete_id", nullable = false, length = 36)
    private String athleteId;

    @Column(name = "seance_id", nullable = false, length = 36)
    private String seanceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_metrique", nullable = false, length = 30)
    private TypeMetrique type;

    @Column(name = "valeur", nullable = false)
    private double valeur;

    @Column(name = "horodatage", nullable = false)
    private Instant horodatage;

    @Column(name = "seuil_min", nullable = false)
    private double seuilMin;

    @Column(name = "seuil_max", nullable = false)
    private double seuilMax;

    @Column(name = "lue", nullable = false)
    private boolean lue;

    protected AlerteJpa() { }

    public AlerteJpa(String id, String athleteId, String seanceId, TypeMetrique type, double valeur,
                     Instant horodatage, double seuilMin, double seuilMax, boolean lue) {
        this.id = id;
        this.athleteId = athleteId;
        this.seanceId = seanceId;
        this.type = type;
        this.valeur = valeur;
        this.horodatage = horodatage;
        this.seuilMin = seuilMin;
        this.seuilMax = seuilMax;
        this.lue = lue;
    }

    public String getId() { return id; }
    public String getAthleteId() { return athleteId; }
    public String getSeanceId() { return seanceId; }
    public TypeMetrique getType() { return type; }
    public double getValeur() { return valeur; }
    public Instant getHorodatage() { return horodatage; }
    public double getSeuilMin() { return seuilMin; }
    public double getSeuilMax() { return seuilMax; }
    public boolean isLue() { return lue; }
}
