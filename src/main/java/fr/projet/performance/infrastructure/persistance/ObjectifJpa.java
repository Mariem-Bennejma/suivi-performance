package fr.projet.performance.infrastructure.persistance;

import fr.projet.performance.domaine.metrique.TypeMetrique;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "objectif")
public class ObjectifJpa {
    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "athlete_id", nullable = false, length = 36)
    private String athleteId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_metrique", nullable = false, length = 30)
    private TypeMetrique type;

    @Column(name = "valeur_cible", nullable = false)
    private double valeurCible;

    @Column(name = "echeance", nullable = false)
    private LocalDate echeance;

    @Column(name = "atteint", nullable = false)
    private boolean atteint;

    protected ObjectifJpa() { }

    public ObjectifJpa(String id, String athleteId, TypeMetrique type, double valeurCible,
                       LocalDate echeance, boolean atteint) {
        this.id = id;
        this.athleteId = athleteId;
        this.type = type;
        this.valeurCible = valeurCible;
        this.echeance = echeance;
        this.atteint = atteint;
    }

    public String getId() { return id; }
    public TypeMetrique getType() { return type; }
    public double getValeurCible() { return valeurCible; }
    public LocalDate getEcheance() { return echeance; }
    public boolean isAtteint() { return atteint; }
}
