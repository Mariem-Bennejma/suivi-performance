package fr.projet.performance.application;

import fr.projet.performance.domaine.IntrouvableException;
import fr.projet.performance.domaine.athlete.Athlete;
import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.athlete.AthleteRepository;
import fr.projet.performance.domaine.athlete.Seuil;
import fr.projet.performance.domaine.entraineur.EntraineurId;
import fr.projet.performance.domaine.metrique.TypeMetrique;
import org.springframework.transaction.annotation.Transactional;

/** UC10 – Définir un seuil (acteur : Entraîneur). */
public class DefinirSeuil {

    private final AthleteRepository athletes;

    public DefinirSeuil(AthleteRepository athletes) {
        this.athletes = athletes;
    }

    @Transactional
    public void executer(EntraineurId entraineur, AthleteId athleteId, TypeMetrique type, double min, double max) {
        Athlete athlete = athletes.trouverParId(athleteId)
                .orElseThrow(() -> new IntrouvableException("Athlète introuvable"));
        athlete.definirSeuil(entraineur, new Seuil(type, min, max));              // R8, R9
        athletes.sauvegarder(athlete);
    }
}
