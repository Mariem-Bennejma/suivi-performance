package fr.projet.performance.infrastructure.capteur;

import fr.projet.performance.application.EnregistrerMesure;
import fr.projet.performance.domaine.IntrouvableException;
import fr.projet.performance.domaine.RegleMetierException;
import fr.projet.performance.domaine.metrique.TypeMetrique;
import fr.projet.performance.domaine.seance.Mesure;
import fr.projet.performance.domaine.seance.Seance;
import fr.projet.performance.domaine.seance.SeanceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Random;

/**
 * Acteur secondaire « Capteur » simulé : toutes les X secondes, pour chaque séance en cours,
 * il envoie une distance cumulée, une vitesse et une fréquence cardiaque.
 * Il passe par le même cas d'utilisation qu'un vrai capteur (EnregistrerMesure).
 * Désactivable avec capteur.simulation.active=false.
 */
@Component
@ConditionalOnProperty(name = "capteur.simulation.active", havingValue = "true", matchIfMissing = true)
public class SimulateurCapteur {

    private static final Logger LOG = LoggerFactory.getLogger(SimulateurCapteur.class);

    private final SeanceRepository seances;
    private final EnregistrerMesure enregistrerMesure;
    private final Clock horloge;
    private final Random hasard = new Random();
    /** Le capteur attend que l'application soit prête (données de démonstration comprises). */
    private volatile boolean pret = false;

    public SimulateurCapteur(SeanceRepository seances, EnregistrerMesure enregistrerMesure, Clock horloge) {
        this.seances = seances;
        this.enregistrerMesure = enregistrerMesure;
        this.horloge = horloge;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void applicationPrete() {
        pret = true;
        LOG.info("Capteur simulé actif : une mesure de chaque type par séance en cours, à intervalle régulier.");
    }

    @Scheduled(fixedDelayString = "${capteur.simulation.periode-ms:5000}", initialDelay = 5000)
    public void emettre() {
        if (!pret) return;
        for (Seance seance : seances.trouverToutesEnCours()) {
            try {
                emettrePour(seance);
            } catch (RegleMetierException | IntrouvableException e) {
                LOG.debug("Mesure ignorée pour la séance {} : {}", seance.id(), e.getMessage());
            } catch (RuntimeException e) {
                LOG.warn("Le capteur simulé n'a pas pu envoyer de mesure : {}", e.getMessage());
            }
        }
    }

    private void emettrePour(Seance seance) {
        Instant maintenant = horloge.instant();

        double vitesse = arrondir(8 + hasard.nextDouble() * 5);                       // 8 à 13 km/h

        Instant derniereFois = seance.derniereMesure(TypeMetrique.DISTANCE)
                .map(Mesure::instant).orElse(seance.debut());
        double distancePrecedente = seance.derniereMesure(TypeMetrique.DISTANCE)
                .map(Mesure::valeur).orElse(0.0);
        double heures = Duration.between(derniereFois, maintenant).toMillis() / 3_600_000.0;
        double distance = arrondir(distancePrecedente + vitesse * Math.max(0, heures));

        double fcPrecedente = seance.derniereMesure(TypeMetrique.FREQUENCE_CARDIAQUE)
                .map(Mesure::valeur).orElse(105.0);
        double fc = Math.max(95, Math.min(178, fcPrecedente + hasard.nextInt(13) - 5));
        if (hasard.nextDouble() < 0.12) {
            fc = 181 + hasard.nextInt(15);                                           // pic : déclenche une alerte
        }

        enregistrerMesure.executer(seance.id(), new Mesure(TypeMetrique.DISTANCE, distance, maintenant));
        enregistrerMesure.executer(seance.id(), new Mesure(TypeMetrique.VITESSE, vitesse, maintenant));
        enregistrerMesure.executer(seance.id(), new Mesure(TypeMetrique.FREQUENCE_CARDIAQUE, fc, maintenant));
    }

    private static double arrondir(double v) {
        return Math.round(v * 100) / 100.0;
    }
}
