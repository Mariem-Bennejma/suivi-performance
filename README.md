# Suivi de la performance sportive – Projet DDD complet

Application complète : **backend Java 17 · Spring Boot 3 · Spring Data JPA · MySQL**, conçu en
**Domain-Driven Design**, et **interface web** (HTML · CSS · JavaScript) qui utilise l'API REST.
Il suit trois métriques d'un athlète : **distance (km)**, **vitesse (km/h)** et **fréquence cardiaque (bpm)**.

- **Domaine** : Sport · **Sous-domaine** : Performance sportive
- **Bounded Context** : Suivi de la performance d'un athlète
- **Acteurs** : Athlète, Entraîneur (principaux) · Capteur (secondaire)

Tout est dans **un seul projet** : un seul programme à lancer, puis on ouvre le navigateur.

| Adresse | Contenu |
|---|---|
| http://localhost:8081 | **l'application** (interface Athlète et Entraîneur) |
| http://localhost:8081/swagger-ui.html | la documentation interactive de l'API REST |

## Dossier de conception DDD

Dans [`docs/conception`](docs/conception) : [Conception-DDD.md](docs/conception/Conception-DDD.md)
(langage ubiquitaire, acteurs, cas d'utilisation détaillés, agrégats, règles métier, événements),
le diagramme de cas d'utilisation ([image](docs/conception/diagramme-cas-utilisation.png) et `.puml`)
et le diagramme de classes (`.puml`). La fiche récapitulative est dans [`docs`](docs).

## Équipe et répartition du travail (Groupe 3)

| Partie | Étudiant(e) | Contenu |
|---|---|---|
| **1. Domaine DDD** | **LIMEME Hiba** | `pom.xml`, agrégats, entités, value objects, services et événements du domaine, tests du domaine |
| **2. Application et base de données** | **BEN NEJMA Mariem** | cas d'utilisation, persistance MySQL (JPA, JdbcTemplate, `schema.sql`), capteur simulé, configuration, test du scénario complet |
| **3. API REST et interface web** | **BEN SAID Balsem** | contrôleurs REST, DTO et validation, gestion des erreurs, interface HTML/CSS/JavaScript, collection Postman, fiche du projet |

---

## 1. Installer les outils (une seule fois)

| Outil | Où le trouver | Vérifier |
|---|---|---|
| **JDK 17** (ou plus) | adoptium.net → Temurin 17 | `java -version` |
| **IntelliJ IDEA Community** (contient Maven) | jetbrains.com/idea | – |
| **MySQL 8** *ou* **XAMPP** (MariaDB) | dev.mysql.com/downloads/installer ou apachefriends.org | MySQL démarré sur le port 3306 |
| **Postman** (facultatif) | postman.com/downloads | – |

## 2. Lancer le projet, pas à pas

**Étape 1 – Démarrer MySQL.**
- Avec XAMPP : ouvrir le *XAMPP Control Panel* → **Start** sur la ligne *MySQL*.
- Avec MySQL Installer : le service MySQL démarre tout seul avec Windows.

**Étape 2 – Ouvrir le projet.**
Décompresser le zip → IntelliJ → **File › Open** → choisir le dossier `suivi-performance`
(celui qui contient `pom.xml`) → **Trust Project**. Attendre la fin du chargement Maven
(barre en bas à droite). Si IntelliJ le demande, choisir le **SDK 17** (*File › Project Structure › SDK*).

**Étape 3 – Mettre son mot de passe MySQL.**
Ouvrir `src/main/resources/application.properties` :

```properties
spring.datasource.username=root
spring.datasource.password=        ← votre mot de passe (vide par défaut avec XAMPP)
```

La base `suivi_performance` et ses tables sont **créées automatiquement**.

**Étape 4 – Démarrer.**
Ouvrir `src/main/java/fr/projet/performance/SuiviPerformanceApplication.java`
→ cliquer sur le **triangle vert ▶** à côté de `main`.
(En ligne de commande, si Maven est installé : `mvn spring-boot:run`.)

Dans la console, attendre la ligne :

```
Started SuiviPerformanceApplication in … seconds
```

**Étape 5 – Utiliser l'application.** Ouvrir **http://localhost:8081** → choisir un profil
(par exemple **Sara Benali**). Pour tester l'API seule : **http://localhost:8081/swagger-ui.html**
→ cliquer sur une route → **Try it out** → **Execute**.

**Étape 6 (facultatif) – Postman.** Dans Postman : **Import** →
`postman/suivi-performance.postman_collection.json` → clic droit sur la collection →
**Run collection**. Les 31 requêtes déroulent tout le scénario et vérifient les codes de réponse ;
les identifiants sont récupérés automatiquement.

**Étape 7 – Voir les données dans MySQL.** Dans phpMyAdmin (XAMPP) ou MySQL Workbench,
ouvrir la base `suivi_performance`. Des requêtes prêtes à l'emploi sont dans `sql/requetes_utiles.sql`.

> Au premier démarrage, des **données de démonstration** sont créées : 2 entraîneurs
> (Leïla Mansour, Marc Dupont), 3 athlètes (Sara Benali, Youssef Amrani, Inès Morel),
> des seuils, des objectifs et des séances passées.
> Un **capteur simulé** envoie des mesures toutes les 5 secondes à chaque séance en cours.

## 3. Scénario de démonstration (soutenance)

1. **Accueil** → cliquer sur **Sara Benali**. Montrer les chiffres clés (calculés en SQL), les
   **objectifs** avec leur barre de progression, les **alertes**, le graphique **distance par semaine**
   et l'**historique**.
2. **Démarrer une séance** → le **capteur simulé** envoie distance, vitesse et fréquence cardiaque ;
   les tuiles et la **courbe de fréquence cardiaque** (avec les seuils min/max) se mettent à jour toutes les 3 secondes.
3. **Simuler le capteur** : Fréquence cardiaque **190** → notification « Seuil dépassé », la tuile passe
   en rouge, une alerte apparaît (UC13, extension de UC11).
4. Essayer **400 bpm** → refusé avec le message de la règle R4.
5. **Terminer la séance** → page **Bilan de séance** : distance totale, vitesse moyenne, FC moyenne et max,
   trois courbes et le tableau de toutes les mesures.
6. **Changer de profil** → **Leïla Mansour** (entraîneur) : ses athlètes en direct (« En séance »,
   alertes non lues) → **Analyser** Sara.
7. Dans l'analyse : progression, alertes, distance et FC moyenne par séance. **Définir un seuil**
   avec min > max → refusé (R8) ; un seuil correct → enregistré. **Définir un objectif** avec une
   échéance passée → refusé (R10).
8. Ouvrir l'analyse de Sara avec **Marc Dupont** (en changeant l'identifiant dans l'adresse) → refusé (R12).
9. Montrer **Swagger**, puis les tables dans **phpMyAdmin / Workbench** et la vue `vue_statistiques_athlete`.

## 4. Problèmes fréquents

| Message dans la console | Solution |
|---|---|
| `Access denied for user 'root'@'localhost'` | mauvais mot de passe à l'étape 3 |
| `Communications link failure` | MySQL n'est pas démarré (étape 1) ou n'utilise pas le port 3306 |
| `Port 8081 was already in use` | `netstat -ano \| findstr :8081` puis `taskkill /PID <numéro> /F`, ou mettre `server.port=9090` dans `application.properties` |
| `release version 17 not supported` | IntelliJ utilise un vieux JDK : choisir le SDK 17 |
| Les dépendances Maven sont en rouge | clic droit sur `pom.xml` → **Maven › Reload project** (Internet nécessaire) |
| Repartir de zéro | `DROP DATABASE suivi_performance;` puis relancer |

---

## 5. Les routes de l'API

### Athlète (`/api/athletes`)

| Méthode | Route | Cas d'utilisation |
|---|---|---|
| GET | `/api/athletes` | lister les athlètes |
| POST | `/api/athletes` | inscrire un athlète |
| GET | `/api/athletes/{id}` | UC5 – athlète, seuils et objectifs |
| POST | `/api/athletes/{id}/seances` | **UC1 – démarrer une séance** |
| GET | `/api/athletes/{id}/seances/en-cours` | séance en cours et ses mesures |
| POST | `/api/athletes/{id}/seances/{seanceId}/terminer` | **UC2 – terminer** (+ UC14 bilan) |
| GET | `/api/athletes/{id}/seances/{seanceId}` | **UC3 – bilan d'une séance** |
| GET | `/api/athletes/{id}/historique` | historique des bilans |
| GET | `/api/athletes/{id}/progression` | **UC4 – progression vers les objectifs** |
| GET | `/api/athletes/{id}/alertes?nonLues=true` | **UC6 – alertes** |
| PATCH | `/api/athletes/{id}/alertes/{alerteId}/lue` | marquer une alerte comme lue |
| GET | `/api/athletes/{id}/statistiques` | statistiques calculées en SQL (vue) |
| GET | `/api/athletes/{id}/statistiques/semaines` | évolution par semaine (GROUP BY) |

### Entraîneur (`/api/entraineurs`)

| Méthode | Route | Cas d'utilisation |
|---|---|---|
| GET / POST | `/api/entraineurs` | lister / inscrire |
| GET | `/api/entraineurs/{id}/athletes` | ses athlètes et leurs alertes non lues |
| GET | `/api/entraineurs/{id}/athletes/{athleteId}/analyse` | **UC7 + UC8 – historique et progression** |
| PUT | `/api/entraineurs/{id}/athletes/{athleteId}/seuils/{type}` | **UC10 – définir un seuil** |
| POST | `/api/entraineurs/{id}/athletes/{athleteId}/objectifs` | **UC9 – définir un objectif** |

### Capteur (`/api/capteur`)

| Méthode | Route | Cas d'utilisation |
|---|---|---|
| GET | `/api/capteur/seances-en-cours` | séances qui reçoivent des mesures |
| POST | `/api/capteur/seances/{seanceId}/mesures` | **UC11 – enregistrer une mesure** (+ UC12 include, UC13 extend) |

Exemple de corps : `{"type": "FREQUENCE_CARDIAQUE", "valeur": 190}`
Types : `DISTANCE` (km cumulés), `VITESSE` (km/h), `FREQUENCE_CARDIAQUE` (bpm).

### Codes de réponse

| Code | Sens |
|---|---|
| 200 / 201 / 204 | succès / créé / succès sans contenu |
| 400 | données invalides (champ manquant, JSON mal formé, type inconnu) avec la liste des champs |
| 404 | athlète, entraîneur, séance ou alerte introuvable |
| 409 | **règle métier non respectée** (le message dit laquelle) |

Les erreurs suivent le format standard `ProblemDetail` :

```json
{ "status": 409, "title": "Règle métier non respectée",
  "detail": "Une séance est déjà en cours pour cet athlète" }
```

---

## 6. Architecture (hexagonale, DDD)

```
fr/projet/performance/
├── domaine/            ← cœur métier : aucune dépendance à Spring ni à MySQL
│   ├── seance/         Seance (racine d'agrégat), Mesure (VO), BilanDeSeance (VO),
│   │                   CalculateurDeBilan (service du domaine), SeanceRepository (port)
│   ├── athlete/        Athlete (racine), Seuil (VO), Objectif (entité), AthleteRepository
│   ├── entraineur/     Entraineur (racine), EntraineurRepository
│   ├── alerte/         Alerte (racine), VerificateurDeSeuils (service du domaine), AlerteRepository
│   ├── progression/    AnalyseurDeProgression (service du domaine)
│   ├── metrique/       TypeMetrique, Unite (VO)
│   └── evenement/      SeanceDemarree, MesureEnregistree, SeuilDepasse, SeanceTerminee, ObjectifAtteint
├── application/        un service par cas d'utilisation, @Transactional
│   └── statistiques/   port de lecture (CQRS léger) : les statistiques sont calculées par MySQL
├── infrastructure/
│   ├── persistance/    entités JPA (= tables), Spring Data, adaptateurs MySQL, JdbcTemplate
│   ├── capteur/        SimulateurCapteur (tâche planifiée @Scheduled)
│   ├── evenement/      publication des événements du domaine (Spring events)
│   └── config/         assemblage des beans, données de démonstration
└── interfaces/api/     contrôleurs REST, DTO + validation, gestion des erreurs

src/main/resources/static/          ← l'interface web (servie par Spring Boot)
├── index.html                      page unique
├── css/app.css                     mise en page
└── js/
    ├── app.js                      routeur (#/athlete/…, #/entraineur/…)
    ├── api.js                      tous les appels fetch() vers l'API REST
    ├── graphiques.js               courbes et barres en SVG (sans bibliothèque)
    └── pages/                      accueil, athlete, seance, entraineur, analyse
```

L'interface ne touche jamais la base : elle passe **uniquement par l'API REST**, comme le ferait
une application mobile. Le backend reste donc indépendant de l'interface.

Sens des dépendances : `interfaces → application → domaine ← infrastructure`.
Le domaine déclare les interfaces des repositories ; l'infrastructure les implémente avec MySQL.
Les objets du domaine ne sortent jamais de l'API : ils sont convertis en **DTO**.

### Techniques backend utilisées

| Notion | Où |
|---|---|
| API REST (GET, POST, PUT, PATCH, codes HTTP) | `interfaces/api/*ApiController` |
| DTO (records) et validation `@Valid`, `@NotNull`, `@Positive` | `interfaces/api/dto` |
| Gestion centralisée des erreurs `@RestControllerAdvice` | `GestionErreursApi` |
| Injection de dépendances, `@Configuration`, `@Bean` | `ConfigurationApplication` |
| Transactions `@Transactional` | couche `application`, adaptateurs MySQL |
| Spring Data JPA (méthodes dérivées, `@Query`, `@Modifying`) | `infrastructure/persistance` |
| SQL pur avec `JdbcTemplate` (agrégats, GROUP BY, vue) | `LectureStatistiquesMySql` |
| Événements (`ApplicationEventPublisher`, `@EventListener`) | `infrastructure/evenement` |
| Tâche planifiée `@Scheduled` | `SimulateurCapteur` |
| Documentation OpenAPI / Swagger | `springdoc`, annotations `@Operation` |
| Tests unitaires JUnit 5 | `src/test` |
| Interface : `fetch()`, JSON, mise à jour en direct, graphiques SVG | `src/main/resources/static` |

---

## 7. Base de données MySQL

Schéma écrit à la main dans `src/main/resources/schema.sql` (Hibernate ne génère rien) :

| Table | Rôle | Contraintes |
|---|---|---|
| `entraineur` | racine d'agrégat | PK |
| `athlete` | racine d'agrégat | FK → entraineur |
| `seuil` | VO de l'agrégat Athlète | `UNIQUE(athlete_id, type_metrique)` (R8), `CHECK(valeur_min < valeur_max)` |
| `objectif` | entité de l'agrégat Athlète | FK → athlete |
| `seance` | racine d'agrégat ; colonnes du bilan NULL tant qu'elle est en cours | FK, index `(athlete_id, statut)` |
| `mesure` | VO de l'agrégat Séance | `UNIQUE(seance_id, ordre)`, FK → seance |
| `alerte` | racine d'agrégat | FK → athlete et seance, index `(athlete_id, lue)` |
| `vue_statistiques_athlete` | **vue** : totaux et records par athlète | LEFT JOIN, COUNT, SUM, AVG, MAX, sous-requête |

Les règles importantes sont protégées **deux fois** : dans le domaine (Java) et dans la base (contraintes).

## 8. Règles métier

| N° | Règle | Code | Réponse API |
|---|---|---|---|
| R1 | Une seule séance en cours par athlète | `DemarrerSeance` | 409 |
| R2 | Mesure seulement sur une séance en cours | `Seance.enregistrer()` | 409 |
| R3 | Mesure pas avant le début de la séance | `Seance.enregistrer()` | 409 |
| R4 | Valeurs plausibles : 0–500 km, 0–60 km/h, 30–230 bpm | `Mesure`, `TypeMetrique` | 409 |
| R5 | L'unité dépend du type de métrique | `TypeMetrique` | – |
| R6 | Fin après début ; séance terminée figée | `Seance.terminer()` | 409 |
| R7 | Bilan : distance totale, vitesse = distance / durée, FC moyenne et max | `CalculateurDeBilan` | – |
| R8 | Seuil min < max ; un seuil par type | `Seuil`, `Athlete` + contraintes SQL | 409 |
| R9 | Seul l'entraîneur référent modifie seuils et objectifs | `Athlete` | 409 |
| R10 | Échéance d'un objectif dans le futur | `Objectif.fixer()` | 409 |
| R11 | Alerte si une mesure sort du seuil | `Seuil`, `VerificateurDeSeuils` | `alerteGeneree: true` |
| R12 | Chacun n'accède qu'à ses données | `ConsulterSuivi`, cas d'utilisation | 409 |

## 9. Tests

```bash
mvn test
```

18 tests JUnit 5, sans base de données : règles des agrégats, calcul du bilan, progression,
et un scénario complet de tous les cas d'utilisation avec des repositories en mémoire.

## 10. Réglages (`application.properties`)

| Propriété | Effet |
|---|---|
| `capteur.simulation.active=false` | arrête le capteur simulé |
| `capteur.simulation.periode-ms=5000` | intervalle d'envoi du capteur |
| `demo.donnees=false` | pas de données de démonstration |
| `spring.jpa.show-sql=true` | affiche les requêtes SQL de Hibernate |
| `server.port=8081` | port de l'application (à changer s'il est occupé) |
