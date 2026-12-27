package fr.projet.performance.infrastructure.persistance;

import fr.projet.performance.domaine.metrique.TypeMetrique;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "seuil")
public class SeuilJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "athlete_id", nullable = false, length = 36)
    private String athleteId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_metrique", nullable = false, length = 30)
    private TypeMetrique type;

    @Column(name = "valeur_min", nullable = false)
    private double min;

    @Column(name = "valeur_max", nullable = false)
    private double max;

    protected SeuilJpa() { }

    public SeuilJpa(String athleteId, TypeMetrique type, double min, double max) {
        this.athleteId = athleteId;
        this.type = type;
        this.min = min;
        this.max = max;
    }

    public TypeMetrique getType() { return type; }
    public double getMin() { return min; }
    public double getMax() { return max; }
}
