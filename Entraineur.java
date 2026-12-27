package fr.projet.performance.domaine.entraineur;

import fr.projet.performance.domaine.RegleMetierException;

import java.util.Objects;

/** Racine de l'agrégat Entraîneur. */
public final class Entraineur {

    private final EntraineurId id;
    private final String nom;

    private Entraineur(EntraineurId id, String nom) {
        this.id = Objects.requireNonNull(id);
        if (nom == null || nom.isBlank()) throw new RegleMetierException("Le nom de l'entraîneur est obligatoire");
        this.nom = nom.trim();
    }

    public static Entraineur inscrire(String nom) { return new Entraineur(EntraineurId.nouveau(), nom); }

    public static Entraineur reconstituer(EntraineurId id, String nom) { return new Entraineur(id, nom); }

    public EntraineurId id() { return id; }
    public String nom() { return nom; }
}
