package fr.projet.performance.application;

import fr.projet.performance.domaine.alerte.Alerte;
import fr.projet.performance.domaine.alerte.AlerteId;
import fr.projet.performance.domaine.alerte.AlerteRepository;
import fr.projet.performance.domaine.athlete.Athlete;
import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.athlete.AthleteRepository;
import fr.projet.performance.domaine.entraineur.Entraineur;
import fr.projet.performance.domaine.entraineur.EntraineurId;
import fr.projet.performance.domaine.entraineur.EntraineurRepository;
import fr.projet.performance.domaine.evenement.EvenementDomaine;
import fr.projet.performance.domaine.evenement.PublieurEvenements;
import fr.projet.performance.domaine.seance.Seance;
import fr.projet.performance.domaine.seance.SeanceId;
import fr.projet.performance.domaine.seance.SeanceRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Faux repositories pour tester la couche application sans base de données. */
final class RepositoriesEnMemoire {

    private RepositoriesEnMemoire() { }

    static final class Seances implements SeanceRepository {
        final Map<SeanceId, Seance> donnees = new LinkedHashMap<>();
        public void sauvegarder(Seance s) { donnees.put(s.id(), s); }
        public Optional<Seance> trouverParId(SeanceId id) { return Optional.ofNullable(donnees.get(id)); }
        public Optional<Seance> trouverEnCours(AthleteId a) {
            return donnees.values().stream().filter(s -> s.appartientA(a) && s.estEnCours()).findFirst();
        }
        public List<Seance> trouverToutesEnCours() {
            return donnees.values().stream().filter(Seance::estEnCours).toList();
        }
        public List<Seance> trouverTermineesDe(AthleteId a) {
            return donnees.values().stream().filter(s -> s.appartientA(a) && !s.estEnCours())
                    .sorted(Comparator.comparing(Seance::debut).reversed()).toList();
        }
    }

    static final class Athletes implements AthleteRepository {
        final Map<AthleteId, Athlete> donnees = new LinkedHashMap<>();
        public void sauvegarder(Athlete a) { donnees.put(a.id(), a); }
        public Optional<Athlete> trouverParId(AthleteId id) { return Optional.ofNullable(donnees.get(id)); }
        public List<Athlete> trouverParEntraineur(EntraineurId e) {
            return donnees.values().stream().filter(a -> a.estSuiviPar(e)).toList();
        }
        public List<Athlete> trouverTous() { return List.copyOf(donnees.values()); }
    }

    static final class Entraineurs implements EntraineurRepository {
        final Map<EntraineurId, Entraineur> donnees = new LinkedHashMap<>();
        public void sauvegarder(Entraineur e) { donnees.put(e.id(), e); }
        public Optional<Entraineur> trouverParId(EntraineurId id) { return Optional.ofNullable(donnees.get(id)); }
        public List<Entraineur> trouverTous() { return List.copyOf(donnees.values()); }
    }

    static final class Alertes implements AlerteRepository {
        final Map<AlerteId, Alerte> donnees = new LinkedHashMap<>();
        public void sauvegarder(Alerte a) { donnees.put(a.id(), a); }
        public Optional<Alerte> trouverParId(AlerteId id) { return Optional.ofNullable(donnees.get(id)); }
        public List<Alerte> trouverDe(AthleteId a) {
            return donnees.values().stream().filter(x -> x.concerne(a)).toList();
        }
        public long compterNonLuesDe(AthleteId a) {
            return donnees.values().stream().filter(x -> x.concerne(a) && !x.estLue()).count();
        }
    }

    static final class Publieur implements PublieurEvenements {
        final List<EvenementDomaine> publies = new ArrayList<>();
        public void publier(EvenementDomaine e) { publies.add(e); }
    }
}
