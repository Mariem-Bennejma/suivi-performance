package fr.projet.performance.infrastructure.evenement;

import fr.projet.performance.domaine.evenement.EvenementDomaine;
import fr.projet.performance.domaine.evenement.PublieurEvenements;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/** Adaptateur : transmet les événements du domaine au bus d'événements de Spring. */
@Component
public class PublieurEvenementsSpring implements PublieurEvenements {

    private final ApplicationEventPublisher spring;

    public PublieurEvenementsSpring(ApplicationEventPublisher spring) {
        this.spring = spring;
    }

    @Override
    public void publier(EvenementDomaine evenement) {
        spring.publishEvent(evenement);
    }
}
