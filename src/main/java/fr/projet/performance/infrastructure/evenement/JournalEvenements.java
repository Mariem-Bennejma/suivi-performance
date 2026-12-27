package fr.projet.performance.infrastructure.evenement;

import fr.projet.performance.domaine.evenement.EvenementDomaine;
import fr.projet.performance.domaine.evenement.MesureEnregistree;
import fr.projet.performance.domaine.evenement.ObjectifAtteint;
import fr.projet.performance.domaine.evenement.SeanceDemarree;
import fr.projet.performance.domaine.evenement.SeanceTerminee;
import fr.projet.performance.domaine.evenement.SeuilDepasse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Réagit aux événements du domaine. Ici on les écrit dans la console ;
 * on pourrait aussi envoyer un e-mail ou une notification sur téléphone.
 */
@Component
public class JournalEvenements {

    private static final Logger LOG = LoggerFactory.getLogger(JournalEvenements.class);

    @EventListener
    public void surEvenement(EvenementDomaine evenement) {
        // if / instanceof plutôt qu'un switch sur les types : compatible Java 17
        if (evenement instanceof SeanceDemarree e) {
            LOG.info("[ÉVÉNEMENT] Séance démarrée {} pour l'athlète {}", e.seanceId(), e.athleteId());
        } else if (evenement instanceof MesureEnregistree e) {
            LOG.debug("[ÉVÉNEMENT] Mesure enregistrée {}", e.mesure());
        } else if (evenement instanceof SeuilDepasse e) {
            LOG.warn("[ÉVÉNEMENT] SEUIL DÉPASSÉ : {} = {} {} (seuil {} – {})",
                    e.mesure().type().libelle(), e.mesure().valeur(), e.mesure().unite().symbole(),
                    e.seuil().min(), e.seuil().max());
        } else if (evenement instanceof SeanceTerminee e) {
            LOG.info("[ÉVÉNEMENT] Séance terminée {} : {}", e.seanceId(), e.bilan());
        } else if (evenement instanceof ObjectifAtteint e) {
            LOG.info("[ÉVÉNEMENT] Objectif atteint : {} {} pour l'athlète {}",
                    e.type().libelle(), e.valeurCible(), e.athleteId());
        }
    }
}
