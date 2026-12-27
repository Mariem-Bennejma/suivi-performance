package fr.projet.performance.domaine.entraineur;

import java.util.Objects;
import java.util.UUID;

public record EntraineurId(UUID valeur) {
    public EntraineurId {
        Objects.requireNonNull(valeur);
    }
    public static EntraineurId nouveau() { return new EntraineurId(UUID.randomUUID()); }
    public static EntraineurId de(String texte) { return new EntraineurId(UUID.fromString(texte)); }
    @Override public String toString() { return valeur.toString(); }
}
