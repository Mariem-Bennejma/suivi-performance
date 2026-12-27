package fr.projet.performance.infrastructure.persistance;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Ligne de la table « entraineur ». Classe technique : aucune règle métier ici. */
@Entity
@Table(name = "entraineur")
public class EntraineurJpa {
    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "nom", nullable = false)
    private String nom;

    protected EntraineurJpa() { }

    public EntraineurJpa(String id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
}
