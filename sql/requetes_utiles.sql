-- Requêtes pour vérifier les données pendant la démonstration.
USE suivi_performance;

-- Athlètes et leur entraîneur
SELECT a.nom AS athlete, e.nom AS entraineur
FROM athlete a JOIN entraineur e ON e.id = a.entraineur_id;

-- Historique d'un athlète (bilans des séances terminées)
SELECT a.nom, s.debut, s.fin, s.distance_totale_km, s.vitesse_moyenne_kmh, s.fc_moyenne, s.fc_max
FROM seance s JOIN athlete a ON a.id = s.athlete_id
WHERE s.statut = 'TERMINEE'
ORDER BY a.nom, s.debut DESC;

-- Séances en cours et nombre de mesures reçues
SELECT a.nom, s.debut, COUNT(m.id) AS nb_mesures
FROM seance s
JOIN athlete a ON a.id = s.athlete_id
LEFT JOIN mesure m ON m.seance_id = s.id
WHERE s.statut = 'EN_COURS'
GROUP BY a.nom, s.debut;

-- Alertes non lues par athlète
SELECT a.nom, COUNT(*) AS alertes_non_lues
FROM alerte al JOIN athlete a ON a.id = al.athlete_id
WHERE al.lue = FALSE
GROUP BY a.nom;

-- Seuils et objectifs
SELECT a.nom, s.type_metrique, s.valeur_min, s.valeur_max FROM seuil s JOIN athlete a ON a.id = s.athlete_id;
SELECT a.nom, o.type_metrique, o.valeur_cible, o.echeance, o.atteint FROM objectif o JOIN athlete a ON a.id = o.athlete_id;

-- Repartir de zéro (les données de démonstration seront recréées au prochain démarrage)
-- DROP DATABASE suivi_performance;

-- Statistiques calculées par la vue (comme GET /api/athletes/{id}/statistiques)
SELECT * FROM vue_statistiques_athlete ORDER BY distance_cumulee_km DESC;

-- Classement des athlètes par record de distance
SELECT nom, record_distance_km, record_vitesse_kmh
FROM vue_statistiques_athlete
ORDER BY record_distance_km DESC;
