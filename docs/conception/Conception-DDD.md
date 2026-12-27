# Projet DDD – Suivi de la performance sportive

> **Note :** ce document est le dossier de conception DDD du projet. Le code de référence est celui du dossier `src/` : l'extrait de code Java de la section 10 est une version simplifiée (dans le projet final, toutes les règles lèvent `RegleMetierException`). Les diagrammes sont aussi fournis en fichiers `.puml` (à coller sur plantuml.com) et le diagramme de cas d'utilisation en image `.png`.


Groupe 3 — LIMEME Hiba · BEN NEJMA Mariem · BEN SAID Balsem

## 1. Cadrage

| Élément | Choix |
| --- | --- |
| Domaine | Sport |
| Sous-domaine (cœur de métier) | Performance sportive |
| Bounded Context | Suivi de la performance d'un athlète |
| Métriques suivies | Distance parcourue (km), vitesse moyenne (km/h), fréquence cardiaque (bpm) |

**Problème métier.** Un entraîneur doit savoir, séance après séance, si son athlète progresse vers ses objectifs, et être prévenu tout de suite quand une mesure sort d'une zone sûre (par exemple une fréquence cardiaque trop haute).

**Dans le périmètre :** séances, mesures envoyées par un capteur, bilans de séance, seuils, alertes, objectifs, historique et progression.

**Hors périmètre :** gestion des comptes et des mots de passe (administration technique), nutrition, blessures, paiement. Ces sujets appartiendraient à d'autres Bounded Contexts.

**Pourquoi trois métriques seulement ?** Le domaine reste borné, ce qui permet de modéliser proprement les entités, les value objects et les agrégats au lieu de survoler beaucoup de concepts.

## 2. Langage ubiquitaire

Un seul mot par concept, sans synonyme. Ces mots se retrouvent à l'identique dans les cas d'utilisation, le diagramme de classes et le code.

| Terme | Définition métier | Dans le code |
| --- | --- | --- |
| Athlète | Personne dont la performance sportive est suivie. | `Athlete` |
| Entraîneur | Personne qui suit, analyse et encadre les athlètes. | `Entraineur` |
| Séance | Période d'activité sportive d'un athlète, avec un début et une fin. | `Seance` |
| Capteur | Appareil (montre, ceinture cardiaque) qui transmet automatiquement des mesures pendant une séance. | acteur externe |
| Type de métrique | Grandeur suivie : Distance, Vitesse ou Fréquence cardiaque. | `TypeMetrique` |
| Unité | Unité d'un type de métrique : km, km/h, bpm. | `Unite` |
| Mesure | Valeur d'un type de métrique relevée à un instant donné pendant une séance. | `Mesure` |
| Bilan de séance | Synthèse d'une séance terminée : distance totale, vitesse moyenne, fréquence cardiaque moyenne et maximale. | `BilanDeSeance` |
| Seuil | Plage autorisée \[min, max\] fixée par l'entraîneur pour un type de métrique et un athlète. | `Seuil` |
| Alerte | Notification générée quand une mesure sort d'un seuil. | `Alerte` |
| Objectif | Valeur cible d'un type de métrique, fixée par l'entraîneur pour un athlète, avec une échéance. | `Objectif` |
| Historique | Liste chronologique des bilans de séance d'un athlète. | `Historique` |
| Progression | Évolution des bilans dans l'historique, comparée à l'objectif. | `Progression` |

Phrase type pour l'oral : « Le capteur transmet une mesure de fréquence cardiaque pendant une séance ; si elle sort du seuil défini par l'entraîneur, le système génère une alerte. »

## 3. Acteurs et diagramme de cas d'utilisation

| Acteur | Type | Rôle |
| --- | --- | --- |
| Athlète | Principal (humain) | Démarre et termine ses séances, consulte ses bilans, sa progression, ses objectifs et ses alertes. |
| Entraîneur | Principal (humain) | Consulte l'historique, analyse la progression, définit les objectifs et les seuils. |
| Capteur | Secondaire (système externe) | Envoie les mesures automatiquement pendant la séance. |

L'Administrateur n'est pas modélisé : gérer les comptes relève de l'administration technique, pas du métier « performance sportive ».

![Diagramme de cas d'utilisation](diagramme-cas-utilisation.png)

Code PlantUML (fichier `diagramme-cas-utilisation.puml`) :

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle

actor "Athlète" as Athlete
actor "Entraîneur" as Coach
actor "Capteur" as Sensor <<système>>

rectangle "Suivi de la performance sportive" {
  usecase "Démarrer une séance" as UC1
  usecase "Terminer une séance" as UC2
  usecase "Consulter le bilan\nd'une séance" as UC3
  usecase "Consulter sa progression" as UC4
  usecase "Consulter ses objectifs" as UC5
  usecase "Consulter ses alertes" as UC6
  usecase "Consulter l'historique\nd'un athlète" as UC7
  usecase "Analyser la progression\nd'un athlète" as UC8
  usecase "Définir un objectif" as UC9
  usecase "Définir un seuil" as UC10
  usecase "Enregistrer une mesure" as UC11
  usecase "Vérifier les seuils" as UC12
  usecase "Générer une alerte" as UC13
  usecase "Calculer le bilan\nde séance" as UC14
}

Athlete --> UC1
Athlete --> UC2
Athlete --> UC3
Athlete --> UC4
Athlete --> UC5
Athlete --> UC6
Coach --> UC7
Coach --> UC8
Coach --> UC9
Coach --> UC10
Sensor --> UC11

UC11 ..> UC12 : <<include>>
UC2  ..> UC14 : <<include>>
UC8  ..> UC7  : <<include>>
UC13 ..> UC11 : <<extend>>\n[seuil dépassé]
@enduml
```

**À savoir expliquer :**

- **include** : le cas inclus est *toujours* exécuté. Enregistrer une mesure vérifie toujours les seuils ; terminer une séance calcule toujours le bilan.
- **extend** : le cas qui étend n'a lieu que *sous condition*. Une alerte n'est générée que si le seuil est dépassé. La flèche part de l'extension (Générer une alerte) vers le cas de base (Enregistrer une mesure).

## 4. Descriptions textuelles des cas d'utilisation principaux

### UC11 – Enregistrer une mesure

| Rubrique | Contenu |
| --- | --- |
| Acteur | Capteur |
| Précondition | Une séance de l'athlète est en cours. |
| Déclencheur | Le capteur envoie une valeur (type de métrique, valeur, instant). |
| Scénario nominal | 1. Le système retrouve la séance en cours. 2. Il vérifie que la valeur est plausible et que l'instant est après le début de la séance. 3. Il ajoute la mesure à la séance. 4. Il vérifie les seuils de l'athlète (include UC12). |
| Extension | 4a. La mesure sort du seuil : le système génère une alerte (extend UC13). |
| Exceptions | 2a. Aucune séance en cours ou séance terminée : la mesure est refusée. 2b. Valeur impossible (ex. 400 bpm) : la mesure est refusée. |
| Postcondition | La mesure fait partie de la séance ; une alerte existe si un seuil a été dépassé. |

### UC2 – Terminer une séance

| Rubrique | Contenu |
| --- | --- |
| Acteur | Athlète |
| Précondition | La séance est en cours. |
| Scénario nominal | 1. L'athlète demande la fin de la séance. 2. Le système fixe l'heure de fin. 3. Il calcule le bilan de séance (include UC14). 4. La séance passe à l'état Terminée et ne peut plus recevoir de mesure. |
| Exceptions | 2a. L'heure de fin est antérieure au début : refus. 1a. Séance déjà terminée : refus. |
| Postcondition | Le bilan est enregistré et apparaît dans l'historique. |

### UC10 – Définir un seuil

| Rubrique | Contenu |
| --- | --- |
| Acteur | Entraîneur |
| Précondition | L'athlète est suivi par cet entraîneur. |
| Scénario nominal | 1. L'entraîneur choisit un athlète et un type de métrique. 2. Il saisit une valeur minimale et une valeur maximale. 3. Le système vérifie que min < max. 4. Le nouveau seuil remplace l'ancien pour ce type de métrique. |
| Exceptions | 1a. L'athlète n'est pas suivi par cet entraîneur : refus. 3a. min ≥ max : refus. |
| Postcondition | Les prochaines mesures sont vérifiées avec ce seuil. |

### UC8 – Analyser la progression d'un athlète

| Rubrique | Contenu |
| --- | --- |
| Acteur | Entraîneur |
| Scénario nominal | 1. Le système affiche l'historique de l'athlète (include UC7). 2. Pour chaque objectif, il compare la meilleure valeur atteinte à la valeur cible. 3. Il affiche le pourcentage d'atteinte et l'évolution séance après séance. |
| Exception | 1a. Aucune séance terminée : le système indique qu'il n'y a pas encore de données. |

## 5. Modèle du domaine

### Entité ou value object ?

- **Entité** : possède une identité qui dure dans le temps ; deux entités aux mêmes attributs restent différentes (deux séances de 5 km sont deux séances).
- **Value object** : défini uniquement par ses valeurs, immuable, sans identité ; on le remplace au lieu de le modifier (une mesure « 150 bpm à 10h02 » n'a pas besoin d'identifiant).

### Entités

| Entité | Identité | Attributs principaux |
| --- | --- | --- |
| Athlète | `AthleteId` | nom, entraîneur référent, seuils, objectifs |
| Entraîneur | `EntraineurId` | nom |
| Séance | `SeanceId` | athlète, début, fin, statut, mesures, bilan |
| Objectif | `ObjectifId` | type de métrique, valeur cible, échéance, atteint oui/non |
| Alerte | `AlerteId` | athlète, séance, mesure en cause, seuil, date, lue oui/non |

### Value objects

| Value object | Contenu | Pourquoi c'est un VO |
| --- | --- | --- |
| `TypeMetrique` | DISTANCE, VITESSE, FREQUENCE\_CARDIAQUE + leur unité et leurs bornes plausibles | Liste fermée de valeurs |
| `Unite` | KM, KM\_H, BPM | Liste fermée |
| `Mesure` | type, valeur, instant | Ne change jamais après réception |
| `Seuil` | type, min, max | Modifier un seuil = le remplacer |
| `BilanDeSeance` | distance totale, vitesse moyenne, FC moyenne, FC max | Résultat de calcul, immuable |
| Identifiants (`AthleteId`, `SeanceId`…) | un UUID | Évite de confondre un id d'athlète et un id de séance |

### Agrégats

Un agrégat est un groupe d'objets modifié en un seul bloc et protégé par sa racine : on ne passe que par la racine pour le changer, et la racine fait respecter les règles.

| Agrégat | Racine | Contient | Règles qu'il protège |
| --- | --- | --- | --- |
| **Séance** | `Seance` | liste de `Mesure`, `BilanDeSeance` | pas de mesure hors d'une séance en cours ; fin après début ; bilan calculé à la fin |
| **Athlète** | `Athlete` | liste de `Seuil`, liste d'`Objectif` | un seul seuil par type ; seul l'entraîneur référent modifie seuils et objectifs |
| **Entraîneur** | `Entraineur` | — | — |
| **Alerte** | `Alerte` | référence à la mesure et au seuil | une alerte lue ne redevient pas non lue |

**Les agrégats se référencent par identifiant, jamais par objet** : une `Seance` contient un `AthleteId`, pas un objet `Athlete`. Cela garde les agrégats petits et indépendants.

**Historique et Progression ne sont pas des agrégats** : ils ne sont pas stockés, ils sont calculés à la demande à partir des séances terminées (modèles de lecture).

## 6. Règles métier et invariants

| N° | Règle | Protégée par |
| --- | --- | --- |
| R1 | Un athlète ne peut avoir qu'une seule séance en cours à la fois. | Service applicatif (vérifie avant de démarrer) |
| R2 | Une mesure ne peut être ajoutée qu'à une séance en cours. | `Seance.enregistrer()` |
| R3 | L'instant d'une mesure ne peut pas être antérieur au début de la séance. | `Seance.enregistrer()` |
| R4 | Une valeur doit être plausible : distance 0–500 km, vitesse 0–60 km/h, FC 30–230 bpm. | Constructeur de `Mesure` |
| R5 | L'unité dépend du type de métrique et ne peut pas être choisie librement. | `TypeMetrique` |
| R6 | La fin d'une séance est strictement postérieure à son début ; une séance terminée ne change plus. | `Seance.terminer()` |
| R7 | Le bilan est calculé à la fin : distance totale = dernière distance cumulée transmise ; vitesse moyenne = distance totale / durée ; FC moyenne et FC max sur les mesures de FC. | `CalculateurDeBilan` |
| R8 | Un seuil a toujours min < max ; un athlète a au plus un seuil par type de métrique. | `Seuil`, `Athlete.definirSeuil()` |
| R9 | Seul l'entraîneur référent d'un athlète peut définir ses seuils et ses objectifs. | `Athlete` |
| R10 | L'échéance d'un objectif est dans le futur au moment où il est fixé. | `Objectif` |
| R11 | Une alerte est générée quand une mesure est en dessous du min ou au-dessus du max du seuil correspondant. | `VerificateurDeSeuils` |
| R12 | Un athlète ne consulte que ses propres données ; un entraîneur ne consulte que ses athlètes. | Couche application (autorisation) |

Les bornes de R4 sont des hypothèses raisonnables ; vous pouvez les ajuster si votre enseignante en donne d'autres.

## 7. Événements, services et repositories

### Événements du domaine

Un événement du domaine décrit un fait métier déjà arrivé ; il est nommé au passé.

| Événement | Émis par | Qui réagit |
| --- | --- | --- |
| `SeanceDemarree` | `Seance` | tableau de bord de l'entraîneur |
| `MesureEnregistree` | `Seance` | vérification des seuils |
| `SeuilDepasse` | `VerificateurDeSeuils` | création de l'`Alerte`, notification |
| `SeanceTerminee` | `Seance` | mise à jour de l'historique et de la progression |
| `ObjectifAtteint` | `AnalyseurDeProgression` | notification à l'athlète et à l'entraîneur |

### Services du domaine

Un service du domaine contient une logique métier qui ne rentre naturellement dans aucune entité (elle a besoin de plusieurs objets).

| Service | Rôle |
| --- | --- |
| `CalculateurDeBilan` | Calcule le `BilanDeSeance` à partir des mesures et de la durée (R7). |
| `VerificateurDeSeuils` | Compare une `Mesure` aux `Seuil` de l'athlète et produit une `Alerte` si besoin (R11). Il a besoin de la séance **et** de l'athlète, donc il ne peut pas vivre dans un seul agrégat. |
| `AnalyseurDeProgression` | Construit la `Progression` à partir de l'historique et des objectifs. |

### Repositories

Un repository par racine d'agrégat. L'interface est dans le domaine ; l'implémentation (JPA, mémoire…) est dans l'infrastructure.

| Repository | Méthodes |
| --- | --- |
| `SeanceRepository` | `sauvegarder`, `trouverParId`, `trouverEnCours(athleteId)`, `trouverTermineesDe(athleteId)` |
| `AthleteRepository` | `sauvegarder`, `trouverParId`, `trouverParEntraineur(entraineurId)` |
| `EntraineurRepository` | `sauvegarder`, `trouverParId` |
| `AlerteRepository` | `sauvegarder`, `trouverNonLuesDe(athleteId)` |

### Services applicatifs (un par cas d'utilisation)

`DemarrerSeance`, `EnregistrerMesure`, `TerminerSeance`, `DefinirSeuil`, `DefinirObjectif`, `ConsulterHistorique`, `AnalyserProgression`, `ConsulterAlertes`. Ils ne contiennent pas de règle métier : ils chargent les agrégats, appellent le domaine, sauvegardent.

## 8. Diagramme de classes du domaine

À coller sur plantuml.com comme le diagramme de cas d'utilisation.

```plantuml
@startuml
skinparam classAttributeIconSize 0
hide empty members

package "Agrégat Séance" {
  class Seance <<AggregateRoot>> {
    - id : SeanceId
    - athleteId : AthleteId
    - debut : Instant
    - fin : Instant
    - statut : StatutSeance
    + demarrer(athleteId, debut) : Seance
    + enregistrer(m : Mesure)
    + terminer(fin : Instant)
  }
  class Mesure <<ValueObject>> {
    type : TypeMetrique
    valeur : double
    instant : Instant
  }
  class BilanDeSeance <<ValueObject>> {
    distanceTotaleKm : double
    vitesseMoyenneKmH : double
    fcMoyenne : double
    fcMax : double
  }
  enum StatutSeance { EN_COURS\nTERMINEE }
}

package "Agrégat Athlète" {
  class Athlete <<AggregateRoot>> {
    - id : AthleteId
    - nom : String
    - entraineurId : EntraineurId
    + definirSeuil(auteur, s : Seuil)
    + fixerObjectif(auteur, o : Objectif)
  }
  class Seuil <<ValueObject>> {
    type : TypeMetrique
    min : double
    max : double
    + estDepassePar(m : Mesure) : boolean
  }
  class Objectif <<Entity>> {
    id : ObjectifId
    type : TypeMetrique
    valeurCible : double
    echeance : LocalDate
    atteint : boolean
  }
}

package "Agrégat Alerte" {
  class Alerte <<AggregateRoot>> {
    id : AlerteId
    athleteId : AthleteId
    seanceId : SeanceId
    mesure : Mesure
    seuil : Seuil
    lue : boolean
    + marquerCommeLue()
  }
}

class Entraineur <<AggregateRoot>> {
  id : EntraineurId
  nom : String
}

enum TypeMetrique {
  DISTANCE
  VITESSE
  FREQUENCE_CARDIAQUE
}
enum Unite { KM\nKM_H\nBPM }

class CalculateurDeBilan <<DomainService>>
class VerificateurDeSeuils <<DomainService>>

Seance *-- "0..*" Mesure
Seance *-- "0..1" BilanDeSeance
Athlete *-- "0..3" Seuil
Athlete *-- "0..*" Objectif
TypeMetrique --> Unite

Seance ..> Athlete : athleteId
Athlete ..> Entraineur : entraineurId
Alerte ..> Seance : seanceId

CalculateurDeBilan ..> Mesure
VerificateurDeSeuils ..> Seuil
VerificateurDeSeuils ..> Alerte : crée
@enduml
```

Les losanges pleins (`*--`) sont des compositions **à l'intérieur** d'un agrégat. Les flèches en pointillés entre agrégats représentent une référence par identifiant, pas une association d'objets.

## 9. Architecture hexagonale et structure du projet

Le domaine est au centre et ne dépend de rien (ni Spring, ni base de données). Les autres couches dépendent de lui, jamais l'inverse.

| Couche | Contenu | Dépend de |
| --- | --- | --- |
| **Domaine** | entités, value objects, agrégats, services du domaine, événements, interfaces des repositories | rien |
| **Application** | un service par cas d'utilisation (orchestration, transactions) | domaine |
| **Infrastructure** | implémentation des repositories (JPA ou en mémoire), réception des données du capteur | domaine, application |
| **Interface** | contrôleurs REST (ou console) pour l'athlète et l'entraîneur | application |

```text
suivi-performance/
└── src/main/java/fr/projet/performance/
    ├── domaine/
    │   ├── seance/      Seance, SeanceId, Mesure, BilanDeSeance,
    │   │                StatutSeance, SeanceRepository, CalculateurDeBilan
    │   ├── athlete/     Athlete, AthleteId, Seuil, Objectif, AthleteRepository
    │   ├── entraineur/  Entraineur, EntraineurId, EntraineurRepository
    │   ├── alerte/      Alerte, AlerteId, VerificateurDeSeuils, AlerteRepository
    │   ├── metrique/    TypeMetrique, Unite
    │   └── evenement/   EvenementDomaine, SeanceDemarree, MesureEnregistree,
    │                    SeanceTerminee, SeuilDepasse
    ├── application/     DemarrerSeance, EnregistrerMesure, TerminerSeance,
    │                    DefinirSeuil, AnalyserProgression
    ├── infrastructure/  SeanceRepositoryEnMemoire, AthleteRepositoryEnMemoire, ...
    └── interfaces/      SeanceController, EntraineurController
```

Noms des packages et des classes = mots du langage ubiquitaire. C'est ce que l'enseignante vérifiera en premier.

## 10. Code Java du domaine (Java 17+)

Code compilé et testé (Java 21). Les commentaires `R1`…`R11` renvoient aux règles de la section 6. Mettez chaque type dans son propre fichier, dans le package indiqué à la section 9, et rendez publics les types et constructeurs utilisés depuis un autre package.

### Métriques et value objects

```java
public enum Unite { KM, KM_H, BPM }

public enum TypeMetrique {
    DISTANCE(Unite.KM, 0, 500),
    VITESSE(Unite.KM_H, 0, 60),
    FREQUENCE_CARDIAQUE(Unite.BPM, 30, 230);

    private final Unite unite;
    private final double minPlausible;
    private final double maxPlausible;

    TypeMetrique(Unite unite, double minPlausible, double maxPlausible) {
        this.unite = unite;
        this.minPlausible = minPlausible;
        this.maxPlausible = maxPlausible;
    }
    public Unite unite() { return unite; }
    public boolean estPlausible(double valeur) {
        return valeur >= minPlausible && valeur <= maxPlausible;
    }
}

public record SeanceId(UUID valeur) {
    public static SeanceId nouveau() { return new SeanceId(UUID.randomUUID()); }
}
// AthleteId, EntraineurId et AlerteId : même modèle

public record Mesure(TypeMetrique type, double valeur, Instant instant) {
    public Mesure {
        Objects.requireNonNull(type, "type obligatoire");
        Objects.requireNonNull(instant, "instant obligatoire");
        if (!type.estPlausible(valeur))                                   // R4
            throw new IllegalArgumentException("Valeur non plausible pour " + type + " : " + valeur);
    }
    public Unite unite() { return type.unite(); }                        // R5
}

public record Seuil(TypeMetrique type, double min, double max) {
    public Seuil {
        Objects.requireNonNull(type);
        if (min >= max) throw new IllegalArgumentException("min doit être < max"); // R8
    }
    public boolean estDepassePar(Mesure m) {                               // R11
        return m.type() == type && (m.valeur() < min || m.valeur() > max);
    }
}

public record BilanDeSeance(double distanceTotaleKm, double vitesseMoyenneKmH,
                            double fcMoyenne, double fcMax) { }
```

### Événements du domaine

```java
public sealed interface EvenementDomaine
        permits SeanceDemarree, MesureEnregistree, SeanceTerminee, SeuilDepasse { }

public record SeanceDemarree(SeanceId seanceId, AthleteId athleteId, Instant debut) implements EvenementDomaine { }
public record MesureEnregistree(SeanceId seanceId, AthleteId athleteId, Mesure mesure) implements EvenementDomaine { }
public record SeanceTerminee(SeanceId seanceId, AthleteId athleteId, BilanDeSeance bilan) implements EvenementDomaine { }
public record SeuilDepasse(SeanceId seanceId, AthleteId athleteId, Mesure mesure, Seuil seuil) implements EvenementDomaine { }
```

### Agrégat Séance

```java
public enum StatutSeance { EN_COURS, TERMINEE }

public final class Seance {
    private final SeanceId id;
    private final AthleteId athleteId;
    private final Instant debut;
    private Instant fin;
    private StatutSeance statut;
    private final List<Mesure> mesures = new ArrayList<>();
    private BilanDeSeance bilan;
    private final List<EvenementDomaine> evenements = new ArrayList<>();

    private Seance(SeanceId id, AthleteId athleteId, Instant debut) {
        this.id = Objects.requireNonNull(id);
        this.athleteId = Objects.requireNonNull(athleteId);
        this.debut = Objects.requireNonNull(debut);
        this.statut = StatutSeance.EN_COURS;
    }

    public static Seance demarrer(AthleteId athleteId, Instant debut) {
        Seance s = new Seance(SeanceId.nouveau(), athleteId, debut);
        s.evenements.add(new SeanceDemarree(s.id, athleteId, debut));
        return s;
    }

    public void enregistrer(Mesure mesure) {
        if (statut != StatutSeance.EN_COURS)                               // R2
            throw new IllegalStateException("La séance n'est pas en cours");
        if (mesure.instant().isBefore(debut))                              // R3
            throw new IllegalArgumentException("Mesure antérieure au début de la séance");
        mesures.add(mesure);
        evenements.add(new MesureEnregistree(id, athleteId, mesure));
    }

    public void terminer(Instant fin) {
        if (statut != StatutSeance.EN_COURS)
            throw new IllegalStateException("Séance déjà terminée");
        if (!fin.isAfter(debut))                                           // R6
            throw new IllegalArgumentException("La fin doit être après le début");
        this.fin = fin;
        this.statut = StatutSeance.TERMINEE;
        this.bilan = CalculateurDeBilan.calculer(mesures, Duration.between(debut, fin)); // R7
        evenements.add(new SeanceTerminee(id, athleteId, bilan));
    }

    public SeanceId id() { return id; }
    public AthleteId athleteId() { return athleteId; }
    public StatutSeance statut() { return statut; }
    public Optional<BilanDeSeance> bilan() { return Optional.ofNullable(bilan); }
    public List<Mesure> mesures() { return List.copyOf(mesures); }   // copie : personne ne modifie la liste de l'extérieur

    public List<EvenementDomaine> extraireEvenements() {
        List<EvenementDomaine> copie = List.copyOf(evenements);
        evenements.clear();
        return copie;
    }
}
```

### Agrégats Athlète et Alerte

```java
public final class Athlete {
    private final AthleteId id;
    private final String nom;
    private final EntraineurId entraineurId;
    private final Map<TypeMetrique, Seuil> seuils = new EnumMap<>(TypeMetrique.class);

    public Athlete(AthleteId id, String nom, EntraineurId entraineurId) {
        this.id = Objects.requireNonNull(id);
        this.nom = Objects.requireNonNull(nom);
        this.entraineurId = Objects.requireNonNull(entraineurId);
    }

    public void definirSeuil(EntraineurId auteur, Seuil seuil) {
        if (!entraineurId.equals(auteur))                                  // R9
            throw new SecurityException("Seul l'entraîneur référent peut définir un seuil");
        seuils.put(seuil.type(), seuil);                                   // R8 : un seuil par type, remplacé
    }

    public AthleteId id() { return id; }
    public String nom() { return nom; }
    public List<Seuil> seuils() { return List.copyOf(seuils.values()); }
}

public final class Alerte {
    private final AlerteId id;
    private final AthleteId athleteId;
    private final SeanceId seanceId;
    private final Mesure mesure;
    private final Seuil seuil;
    private boolean lue;

    private Alerte(AlerteId id, AthleteId athleteId, SeanceId seanceId, Mesure mesure, Seuil seuil) {
        this.id = id; this.athleteId = athleteId; this.seanceId = seanceId;
        this.mesure = mesure; this.seuil = seuil; this.lue = false;
    }

    public static Alerte generer(AthleteId athleteId, SeanceId seanceId, Mesure mesure, Seuil seuil) {
        return new Alerte(AlerteId.nouveau(), athleteId, seanceId, mesure, seuil);
    }

    public void marquerCommeLue() { this.lue = true; }
    public boolean estLue() { return lue; }
}
```

### Services du domaine

```java
public final class CalculateurDeBilan {
    private CalculateurDeBilan() { }

    public static BilanDeSeance calculer(List<Mesure> mesures, Duration duree) {
        double distance = mesures.stream()
                .filter(m -> m.type() == TypeMetrique.DISTANCE)
                .mapToDouble(Mesure::valeur).max().orElse(0);  // distance cumulée : la plus grande = la dernière
        double heures = duree.toMillis() / 3_600_000.0;
        double vitesse = heures > 0 ? distance / heures : 0;
        DoubleSummaryStatistics fc = mesures.stream()
                .filter(m -> m.type() == TypeMetrique.FREQUENCE_CARDIAQUE)
                .mapToDouble(Mesure::valeur).summaryStatistics();
        double fcMoyenne = fc.getCount() > 0 ? fc.getAverage() : 0;
        double fcMax = fc.getCount() > 0 ? fc.getMax() : 0;
        return new BilanDeSeance(distance, vitesse, fcMoyenne, fcMax);
    }
}

public final class VerificateurDeSeuils {
    public Optional<Alerte> verifier(AthleteId athleteId, SeanceId seanceId,
                                     Mesure mesure, List<Seuil> seuils) {
        return seuils.stream()
                .filter(s -> s.estDepassePar(mesure))
                .findFirst()
                .map(s -> Alerte.generer(athleteId, seanceId, mesure, s));
    }
}
```

### Repositories (interfaces du domaine)

```java
public interface SeanceRepository {
    void sauvegarder(Seance seance);
    Optional<Seance> trouverParId(SeanceId id);
    Optional<Seance> trouverEnCours(AthleteId athleteId);
}

public interface AthleteRepository {
    void sauvegarder(Athlete athlete);
    Optional<Athlete> trouverParId(AthleteId id);
}

public interface AlerteRepository {
    void sauvegarder(Alerte alerte);
}
```

### Service applicatif : Enregistrer une mesure (UC11 + UC12 + UC13)

```java
public final class EnregistrerMesure {
    private final SeanceRepository seances;
    private final AthleteRepository athletes;
    private final AlerteRepository alertes;
    private final VerificateurDeSeuils verificateur = new VerificateurDeSeuils();

    public EnregistrerMesure(SeanceRepository seances, AthleteRepository athletes, AlerteRepository alertes) {
        this.seances = seances; this.athletes = athletes; this.alertes = alertes;
    }

    public void executer(SeanceId seanceId, Mesure mesure) {
        Seance seance = seances.trouverParId(seanceId)
                .orElseThrow(() -> new NoSuchElementException("Séance introuvable"));
        seance.enregistrer(mesure);                                        // UC11
        Athlete athlete = athletes.trouverParId(seance.athleteId())
                .orElseThrow(() -> new NoSuchElementException("Athlète introuvable"));
        verificateur.verifier(athlete.id(), seanceId, mesure, athlete.seuils()) // UC12 (include)
                .ifPresent(alertes::sauvegarder);                          // UC13 (extend)
        seances.sauvegarder(seance);
    }
}
```

### Tests unitaires (JUnit 5)

```java
class SeanceTest {
    private final Instant t0 = Instant.parse("2026-11-23T10:00:00Z");
    private final AthleteId athlete = AthleteId.nouveau();

    @Test
    void le_bilan_est_calcule_a_la_fin_de_la_seance() {
        Seance s = Seance.demarrer(athlete, t0);
        s.enregistrer(new Mesure(TypeMetrique.DISTANCE, 10, t0.plusSeconds(3600)));
        s.enregistrer(new Mesure(TypeMetrique.FREQUENCE_CARDIAQUE, 140, t0.plusSeconds(600)));
        s.enregistrer(new Mesure(TypeMetrique.FREQUENCE_CARDIAQUE, 160, t0.plusSeconds(1200)));
        s.terminer(t0.plusSeconds(3600));

        BilanDeSeance b = s.bilan().orElseThrow();
        assertEquals(10, b.distanceTotaleKm());
        assertEquals(10, b.vitesseMoyenneKmH());   // 10 km en 1 h
        assertEquals(150, b.fcMoyenne());
        assertEquals(160, b.fcMax());
    }

    @Test
    void impossible_d_enregistrer_une_mesure_apres_la_fin() {
        Seance s = Seance.demarrer(athlete, t0);
        s.terminer(t0.plusSeconds(60));
        assertThrows(IllegalStateException.class,
            () -> s.enregistrer(new Mesure(TypeMetrique.VITESSE, 10, t0.plusSeconds(120))));
    }

    @Test
    void une_valeur_impossible_est_refusee() {
        assertThrows(IllegalArgumentException.class,
            () -> new Mesure(TypeMetrique.FREQUENCE_CARDIAQUE, 400, t0));
    }

    @Test
    void une_mesure_hors_seuil_genere_une_alerte() {
        Seuil seuil = new Seuil(TypeMetrique.FREQUENCE_CARDIAQUE, 60, 180);
        Mesure mesure = new Mesure(TypeMetrique.FREQUENCE_CARDIAQUE, 195, t0);
        Optional<Alerte> alerte = new VerificateurDeSeuils()
            .verifier(athlete, SeanceId.nouveau(), mesure, List.of(seuil));
        assertTrue(alerte.isPresent());
    }

    @Test
    void seul_l_entraineur_referent_definit_un_seuil() {
        EntraineurId coach = EntraineurId.nouveau();
        Athlete a = new Athlete(athlete, "Sara", coach);
        assertThrows(SecurityException.class,
            () -> a.definirSeuil(EntraineurId.nouveau(), new Seuil(TypeMetrique.VITESSE, 0, 30)));
    }
}
```

## 11. Préparer la soutenance

| Question probable | Réponse courte |
| --- | --- |
| Pourquoi ce sous-domaine est-il le cœur de métier ? | C'est lui qui apporte la valeur : suivre la performance et prévenir l'entraîneur. Les comptes utilisateurs sont un sous-domaine générique qu'on pourrait acheter tout fait. |
| Pourquoi `Mesure` est-elle un value object ? | Elle n'a pas d'identité propre, elle ne change jamais après réception, et deux mesures de mêmes valeurs sont interchangeables. |
| Pourquoi `Seance` est-elle une racine d'agrégat ? | Elle protège ses règles : pas de mesure après la fin, fin après début, bilan calculé une seule fois. On ne modifie les mesures qu'en passant par elle. |
| Pourquoi ne pas mettre les seuils dans `Seance` ? | Un seuil concerne l'athlète sur toutes ses séances et il est fixé par l'entraîneur ; il appartient donc à l'agrégat Athlète. |
| Pourquoi `VerificateurDeSeuils` est-il un service du domaine ? | Il a besoin de deux agrégats (la mesure de la séance et les seuils de l'athlète). Le mettre dans l'un des deux créerait une dépendance forte. |
| Différence entre include et extend ? | Include = toujours exécuté ; extend = seulement sous condition (ici : seuil dépassé). |
| Pourquoi référencer les agrégats par identifiant ? | Pour garder des agrégats petits, éviter de charger toute la base et pouvoir les modifier dans des transactions séparées. |
| Où sont les règles métier ? | Dans le domaine (constructeurs des VO, méthodes des racines, services du domaine), jamais dans les contrôleurs ni dans la base. |
| Pourquoi la vitesse moyenne n'est-elle pas la moyenne des vitesses ? | Parce que la moyenne des vitesses instantanées est faussée par les pauses et l'irrégularité des envois ; distance / durée donne la vraie vitesse moyenne. |

### Checklist avant de rendre

- [ ] Les trois métriques sont validées avec le groupe.
- [ ] Le diagramme de cas d'utilisation et le diagramme de classes sont générés en image (plantuml.com).
- [ ] Les noms du code sont exactement ceux du langage ubiquitaire.
- [ ] Chaque règle R1–R12 peut être montrée dans le code ou dans un test.
- [ ] Les tests JUnit passent.
- [ ] Chaque membre du groupe sait expliquer un agrégat.
