package fr.projet.performance.interfaces.api.dto;

/** Réponse au capteur. alerte vaut null si la mesure est dans les seuils. */
public record ResultatMesureDto(boolean enregistree, boolean alerteGeneree, AlerteDto alerte) { }
