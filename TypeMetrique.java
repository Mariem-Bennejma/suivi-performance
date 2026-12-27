package fr.projet.performance.domaine.metrique;

/**
 * Value object : les trois grandeurs suivies.
 * Chaque type fixe son unité (R5) et ses bornes plausibles (R4).
 */
public enum TypeMetrique {
    DISTANCE("Distance", Unite.KM, 0, 500, true),
    VITESSE("Vitesse", Unite.KM_H, 0, 60, true),
    FREQUENCE_CARDIAQUE("Fréquence cardiaque", Unite.BPM, 30, 230, false);

    private final String libelle;
    private final Unite unite;
    private final double minPlausible;
    private final double maxPlausible;
    private final boolean plusGrandEstMieux;

    TypeMetrique(String libelle, Unite unite, double minPlausible, double maxPlausible, boolean plusGrandEstMieux) {
        this.libelle = libelle;
        this.unite = unite;
        this.minPlausible = minPlausible;
        this.maxPlausible = maxPlausible;
        this.plusGrandEstMieux = plusGrandEstMieux;
    }

    public String libelle() { return libelle; }
    public Unite unite() { return unite; }

    /** Pour un objectif : vrai pour distance et vitesse, faux pour la fréquence cardiaque (plus basse = meilleure forme). */
    public boolean plusGrandEstMieux() { return plusGrandEstMieux; }

    public boolean estPlausible(double valeur) {
        return valeur >= minPlausible && valeur <= maxPlausible;
    }
}
