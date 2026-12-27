package fr.projet.performance.infrastructure.persistance;

import fr.projet.performance.domaine.RegleMetierException;
import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.seance.BilanDeSeance;
import fr.projet.performance.domaine.seance.Mesure;
import fr.projet.performance.domaine.seance.Seance;
import fr.projet.performance.domaine.seance.SeanceId;
import fr.projet.performance.domaine.seance.SeanceRepository;
import fr.projet.performance.domaine.seance.StatutSeance;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Sauvegarde l'agrégat Séance (séance + mesures). */
@Repository
public class SeanceRepositoryMySql implements SeanceRepository {

    private final SeanceJpaRepository seances;
    private final MesureJpaRepository mesures;

    public SeanceRepositoryMySql(SeanceJpaRepository seances, MesureJpaRepository mesures) {
        this.seances = seances;
        this.mesures = mesures;
    }

    @Override
    @Transactional
    public void sauvegarder(Seance s) {
        String id = s.id().toString();
        // Protection : le capteur simulé ne doit pas « rouvrir » une séance que l'athlète vient de terminer.
        boolean termineeEnBase = seances.findById(id)
                .map(l -> l.getStatut() == StatutSeance.TERMINEE).orElse(false);
        if (termineeEnBase && s.estEnCours()) {
            throw new RegleMetierException("La séance a été terminée entre-temps");
        }
        BilanDeSeance b = s.bilan().orElse(null);
        seances.save(new SeanceJpa(id, s.athleteId().toString(), s.debut(), s.fin().orElse(null), s.statut(),
                b == null ? null : b.distanceTotaleKm(),
                b == null ? null : b.vitesseMoyenneKmH(),
                b == null ? null : b.fcMoyenne(),
                b == null ? null : b.fcMax()));

        // Une mesure n'est jamais modifiée ni supprimée : on n'insère que les nouvelles.
        List<Mesure> toutes = s.mesures();
        int dejaEnBase = (int) mesures.countBySeanceId(id);
        for (int i = dejaEnBase; i < toutes.size(); i++) {
            Mesure m = toutes.get(i);
            mesures.save(new MesureJpa(id, i, m.type(), m.valeur(), m.instant()));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Seance> trouverParId(SeanceId id) {
        return seances.findById(id.toString()).map(this::versDomaine);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Seance> trouverEnCours(AthleteId athleteId) {
        return seances.findFirstByAthleteIdAndStatut(athleteId.toString(), StatutSeance.EN_COURS).map(this::versDomaine);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Seance> trouverToutesEnCours() {
        return seances.findByStatut(StatutSeance.EN_COURS).stream().map(this::versDomaine).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Seance> trouverTermineesDe(AthleteId athleteId) {
        return seances.findByAthleteIdAndStatutOrderByDebutDesc(athleteId.toString(), StatutSeance.TERMINEE)
                .stream().map(this::versDomaine).toList();
    }

    private Seance versDomaine(SeanceJpa ligne) {
        List<Mesure> lesMesures = mesures.findBySeanceIdOrderByOrdre(ligne.getId()).stream()
                .map(m -> new Mesure(m.getType(), m.getValeur(), m.getHorodatage()))
                .toList();
        BilanDeSeance bilan = ligne.getDistanceTotaleKm() == null ? null
                : new BilanDeSeance(ligne.getDistanceTotaleKm(), ligne.getVitesseMoyenneKmH(),
                                    ligne.getFcMoyenne(), ligne.getFcMax());
        return Seance.reconstituer(SeanceId.de(ligne.getId()), AthleteId.de(ligne.getAthleteId()),
                ligne.getDebut(), ligne.getFin(), ligne.getStatut(), lesMesures, bilan);
    }
}
