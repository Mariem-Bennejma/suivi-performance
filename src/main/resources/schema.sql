-- Schéma MySQL du Bounded Context « Suivi de la performance d'un athlète ».
-- Une table par racine d'agrégat (entraineur, athlete, seance, alerte)
-- + les tables de leurs éléments internes (seuil, objectif, mesure).
-- Exécuté à chaque démarrage : IF NOT EXISTS évite de recréer les tables.

CREATE TABLE IF NOT EXISTS entraineur (
    id   CHAR(36)     NOT NULL PRIMARY KEY,
    nom  VARCHAR(100) NOT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS athlete (
    id             CHAR(36)     NOT NULL PRIMARY KEY,
    nom            VARCHAR(100) NOT NULL,
    entraineur_id  CHAR(36)     NOT NULL,
    CONSTRAINT fk_athlete_entraineur FOREIGN KEY (entraineur_id) REFERENCES entraineur (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Agrégat Athlète : un seul seuil par type de métrique (règle R8)
CREATE TABLE IF NOT EXISTS seuil (
    id             BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    athlete_id     CHAR(36)    NOT NULL,
    type_metrique  VARCHAR(30) NOT NULL,
    valeur_min     DOUBLE      NOT NULL,
    valeur_max     DOUBLE      NOT NULL,
    CONSTRAINT uq_seuil UNIQUE (athlete_id, type_metrique),
    CONSTRAINT fk_seuil_athlete FOREIGN KEY (athlete_id) REFERENCES athlete (id),
    CONSTRAINT ck_seuil CHECK (valeur_min < valeur_max)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS objectif (
    id             CHAR(36)    NOT NULL PRIMARY KEY,
    athlete_id     CHAR(36)    NOT NULL,
    type_metrique  VARCHAR(30) NOT NULL,
    valeur_cible   DOUBLE      NOT NULL,
    echeance       DATE        NOT NULL,
    atteint        BOOLEAN     NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_objectif_athlete FOREIGN KEY (athlete_id) REFERENCES athlete (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Agrégat Séance : les colonnes du bilan restent NULL tant que la séance est EN_COURS
CREATE TABLE IF NOT EXISTS seance (
    id                   CHAR(36)    NOT NULL PRIMARY KEY,
    athlete_id           CHAR(36)    NOT NULL,
    debut                DATETIME(6) NOT NULL,
    fin                  DATETIME(6) NULL,
    statut               VARCHAR(20) NOT NULL,
    distance_totale_km   DOUBLE      NULL,
    vitesse_moyenne_kmh  DOUBLE      NULL,
    fc_moyenne           DOUBLE      NULL,
    fc_max               DOUBLE      NULL,
    CONSTRAINT fk_seance_athlete FOREIGN KEY (athlete_id) REFERENCES athlete (id),
    INDEX idx_seance_athlete_statut (athlete_id, statut)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS mesure (
    id             BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    seance_id      CHAR(36)    NOT NULL,
    ordre          INT         NOT NULL,
    type_metrique  VARCHAR(30) NOT NULL,
    valeur         DOUBLE      NOT NULL,
    horodatage     DATETIME(6) NOT NULL,
    CONSTRAINT uq_mesure_ordre UNIQUE (seance_id, ordre),
    CONSTRAINT fk_mesure_seance FOREIGN KEY (seance_id) REFERENCES seance (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS alerte (
    id             CHAR(36)    NOT NULL PRIMARY KEY,
    athlete_id     CHAR(36)    NOT NULL,
    seance_id      CHAR(36)    NOT NULL,
    type_metrique  VARCHAR(30) NOT NULL,
    valeur         DOUBLE      NOT NULL,
    horodatage     DATETIME(6) NOT NULL,
    seuil_min      DOUBLE      NOT NULL,
    seuil_max      DOUBLE      NOT NULL,
    lue            BOOLEAN     NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_alerte_athlete FOREIGN KEY (athlete_id) REFERENCES athlete (id),
    CONSTRAINT fk_alerte_seance FOREIGN KEY (seance_id) REFERENCES seance (id),
    INDEX idx_alerte_athlete (athlete_id, lue)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------------
-- Vue de statistiques (lecture seule) utilisée par GET /api/athletes/{id}/statistiques.
-- Un LEFT JOIN garde les athlètes sans séance ; seules les séances TERMINEE comptent.
-- ---------------------------------------------------------------------------
CREATE OR REPLACE VIEW vue_statistiques_athlete AS
SELECT a.id                                                        AS athlete_id,
       a.nom                                                       AS nom,
       COUNT(s.id)                                                 AS nombre_seances,
       ROUND(COALESCE(SUM(s.distance_totale_km), 0), 2)            AS distance_cumulee_km,
       ROUND(COALESCE(MAX(s.distance_totale_km), 0), 2)            AS record_distance_km,
       ROUND(COALESCE(MAX(s.vitesse_moyenne_kmh), 0), 2)           AS record_vitesse_kmh,
       ROUND(COALESCE(AVG(s.vitesse_moyenne_kmh), 0), 2)           AS vitesse_moyenne_kmh,
       ROUND(COALESCE(MIN(NULLIF(s.fc_moyenne, 0)), 0), 0)         AS meilleure_fc_moyenne,
       COALESCE(SUM(TIMESTAMPDIFF(MINUTE, s.debut, s.fin)), 0)     AS duree_totale_minutes,
       (SELECT COUNT(*) FROM alerte al
        WHERE al.athlete_id = a.id AND al.lue = FALSE)             AS alertes_non_lues
FROM athlete a
LEFT JOIN seance s ON s.athlete_id = a.id AND s.statut = 'TERMINEE'
GROUP BY a.id, a.nom;
