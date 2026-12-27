package fr.projet.performance.infrastructure.config;

import fr.projet.performance.application.ConsulterSuivi;
import fr.projet.performance.application.DefinirSeuil;
import fr.projet.performance.application.DemarrerSeance;
import fr.projet.performance.application.EnregistrerMesure;
import fr.projet.performance.application.FixerObjectif;
import fr.projet.performance.application.InscrireAthlete;
import fr.projet.performance.application.InscrireEntraineur;
import fr.projet.performance.application.MarquerAlerteLue;
import fr.projet.performance.application.TerminerSeance;
import fr.projet.performance.domaine.alerte.AlerteRepository;
import fr.projet.performance.domaine.athlete.AthleteRepository;
import fr.projet.performance.domaine.entraineur.EntraineurRepository;
import fr.projet.performance.domaine.evenement.PublieurEvenements;
import fr.projet.performance.domaine.seance.SeanceRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Le domaine et la couche application ne connaissent pas Spring.
 * C'est ici, dans l'infrastructure, qu'on les assemble (injection de dépendances).
 */
@Configuration
public class ConfigurationApplication {

    @Bean
    public Clock horloge() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public InscrireEntraineur inscrireEntraineur(EntraineurRepository e) {
        return new InscrireEntraineur(e);
    }

    @Bean
    public InscrireAthlete inscrireAthlete(AthleteRepository a, EntraineurRepository e) {
        return new InscrireAthlete(a, e);
    }

    @Bean
    public DemarrerSeance demarrerSeance(SeanceRepository s, AthleteRepository a, PublieurEvenements p, Clock h) {
        return new DemarrerSeance(s, a, p, h);
    }

    @Bean
    public EnregistrerMesure enregistrerMesure(SeanceRepository s, AthleteRepository a,
                                               AlerteRepository al, PublieurEvenements p) {
        return new EnregistrerMesure(s, a, al, p);
    }

    @Bean
    public TerminerSeance terminerSeance(SeanceRepository s, AthleteRepository a, PublieurEvenements p, Clock h) {
        return new TerminerSeance(s, a, p, h);
    }

    @Bean
    public DefinirSeuil definirSeuil(AthleteRepository a) {
        return new DefinirSeuil(a);
    }

    @Bean
    public FixerObjectif fixerObjectif(AthleteRepository a, Clock h) {
        return new FixerObjectif(a, h);
    }

    @Bean
    public MarquerAlerteLue marquerAlerteLue(AlerteRepository al) {
        return new MarquerAlerteLue(al);
    }

    @Bean
    public ConsulterSuivi consulterSuivi(AthleteRepository a, EntraineurRepository e,
                                         SeanceRepository s, AlerteRepository al) {
        return new ConsulterSuivi(a, e, s, al);
    }
}
