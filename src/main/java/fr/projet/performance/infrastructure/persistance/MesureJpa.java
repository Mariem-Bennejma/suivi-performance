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

import java.time.Instant;

/** Ligne de la table « mesure ». « ordre » garde l'ordre d'arrivée des mesures dans la séance. */
@Entity
@Table(name = "mesure")
public class MesureJpa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "seance_id", nullable = false, length = 36)
    private String seanceId;

    @Column(name = "ordre", nullable = false)
    private int ordre;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_metrique", nullable = false, length = 30)
    private TypeMetrique type;

    @Column(name = "valeur", nullable = false)
    private double valeur;

    @Column(name = "horodatage", nullable = false)
    private Instant horodatage;

    protected MesureJpa() { }

    public MesureJpa(String seanceId, int ordre, TypeMetrique type, double valeur, Instant horodatage) {
        this.seanceId = seanceId;
        this.ordre = ordre;
        this.type = type;
        this.valeur = valeur;
        this.horodatage = horodatage;
    }

    public TypeMetrique getType() { return type; }
    public double getValeur() { return valeur; }
    public Instant getHorodatage() { return horodatage; }
}
