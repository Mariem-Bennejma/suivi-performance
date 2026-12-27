package fr.projet.performance.infrastructure.persistance;

import fr.projet.performance.domaine.alerte.Alerte;
import fr.projet.performance.domaine.alerte.AlerteId;
import fr.projet.performance.domaine.alerte.AlerteRepository;
import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.athlete.Seuil;
import fr.projet.performance.domaine.seance.Mesure;
import fr.projet.performance.domaine.seance.SeanceId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AlerteRepositoryMySql implements AlerteRepository {

    private final AlerteJpaRepository jpa;

    public AlerteRepositoryMySql(AlerteJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void sauvegarder(Alerte a) {
        jpa.save(new AlerteJpa(a.id().toString(), a.athleteId().toString(), a.seanceId().toString(),
                a.mesure().type(), a.mesure().valeur(), a.mesure().instant(),
                a.seuil().min(), a.seuil().max(), a.estLue()));
    }

    @Override
    public Optional<Alerte> trouverParId(AlerteId id) {
        return jpa.findById(id.toString()).map(this::versDomaine);
    }

    @Override
    public List<Alerte> trouverDe(AthleteId athleteId) {
        return jpa.findByAthleteIdOrderByHorodatageDesc(athleteId.toString()).stream().map(this::versDomaine).toList();
    }

    @Override
    public long compterNonLuesDe(AthleteId athleteId) {
        return jpa.countByAthleteIdAndLueFalse(athleteId.toString());
    }

    private Alerte versDomaine(AlerteJpa l) {
        return Alerte.reconstituer(AlerteId.de(l.getId()), AthleteId.de(l.getAthleteId()), SeanceId.de(l.getSeanceId()),
                new Mesure(l.getType(), l.getValeur(), l.getHorodatage()),
                new Seuil(l.getType(), l.getSeuilMin(), l.getSeuilMax()),
                l.isLue());
    }
}
