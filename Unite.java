package fr.projet.performance.domaine.metrique;

public enum Unite {
    KM("km"), KM_H("km/h"), BPM("bpm");

    private final String symbole;

    Unite(String symbole) { this.symbole = symbole; }

    public String symbole() { return symbole; }
}
