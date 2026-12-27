package fr.projet.performance.infrastructure.persistance;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "athlete")
public class AthleteJpa {
    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "entraineur_id", nullable = false, length = 36)
    private String entraineurId;

    protected AthleteJpa() { }

    public AthleteJpa(String id, String nom, String entraineurId) {
        this.id = id;
        this.nom = nom;
        this.entraineurId = entraineurId;
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public String getEntraineurId() { return entraineurId; }
}
