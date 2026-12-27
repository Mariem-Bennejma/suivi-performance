package fr.projet.performance.domaine.evenement;

/** Fait métier déjà arrivé, nommé au passé. */
public sealed interface EvenementDomaine
        permits SeanceDemarree, MesureEnregistree, SeanceTerminee, SeuilDepasse, ObjectifAtteint {
}
