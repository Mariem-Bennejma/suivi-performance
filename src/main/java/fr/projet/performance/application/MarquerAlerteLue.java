package fr.projet.performance.application;

import fr.projet.performance.domaine.IntrouvableException;
import fr.projet.performance.domaine.RegleMetierException;
import fr.projet.performance.domaine.alerte.Alerte;
import fr.projet.performance.domaine.alerte.AlerteId;
import fr.projet.performance.domaine.alerte.AlerteRepository;
import fr.projet.performance.domaine.athlete.AthleteId;
import org.springframework.transaction.annotation.Transactional;

/** Partie de UC6 – Consulter ses alertes : l'athlète marque une alerte comme lue. */
public class MarquerAlerteLue {

    private final AlerteRepository alertes;

    public MarquerAlerteLue(AlerteRepository alertes) {
        this.alertes = alertes;
    }

    @Transactional
    public void executer(AlerteId alerteId, AthleteId demandeur) {
        Alerte alerte = alertes.trouverParId(alerteId)
                .orElseThrow(() -> new IntrouvableException("Alerte introuvable"));
        if (!alerte.concerne(demandeur)) {                                       // R12
            throw new RegleMetierException("Cette alerte ne concerne pas cet athlète");
        }
        alerte.marquerCommeLue();
        alertes.sauvegarder(alerte);
    }
}
