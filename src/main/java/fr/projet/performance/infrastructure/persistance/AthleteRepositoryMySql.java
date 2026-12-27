package fr.projet.performance.infrastructure.persistance;

import fr.projet.performance.domaine.athlete.Athlete;
import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.athlete.AthleteRepository;
import fr.projet.performance.domaine.athlete.Objectif;
import fr.projet.performance.domaine.athlete.ObjectifId;
import fr.projet.performance.domaine.athlete.Seuil;
import fr.projet.performance.domaine.entraineur.EntraineurId;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Sauvegarde tout l'agrégat Athlète (athlète + seuils + objectifs) en une seule transaction. */
@Repository
public class AthleteRepositoryMySql implements AthleteRepository {

    private final AthleteJpaRepository athletes;
    private final SeuilJpaRepository seuils;
    private final ObjectifJpaRepository objectifs;

    public AthleteRepositoryMySql(AthleteJpaRepository athletes, SeuilJpaRepository seuils,
                                  ObjectifJpaRepository objectifs) {
        this.athletes = athletes;
        this.seuils = seuils;
        this.objectifs = objectifs;
    }

    @Override
    @Transactional
    public void sauvegarder(Athlete a) {
        String id = a.id().toString();
        athletes.save(new AthleteJpa(id, a.nom(), a.entraineurId().toString()));

        // Les seuils sont des value objects : on remplace l'ensemble.
        seuils.supprimerTousDe(id);
        for (Seuil s : a.seuils()) {
            seuils.save(new SeuilJpa(id, s.type(), s.min(), s.max()));
        }

        // Les objectifs sont des entités : on les met à jour par identifiant.
        for (Objectif o : a.objectifs()) {
            objectifs.save(new ObjectifJpa(o.id().toString(), id, o.type(), o.valeurCible(),
                    o.echeance(), o.estAtteint()));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Athlete> trouverParId(AthleteId id) {
        return athletes.findById(id.toString()).map(this::versDomaine);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Athlete> trouverParEntraineur(EntraineurId entraineurId) {
        return athletes.findByEntraineurIdOrderByNom(entraineurId.toString()).stream().map(this::versDomaine).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Athlete> trouverTous() {
        return athletes.findAllByOrderByNom().stream().map(this::versDomaine).toList();
    }

    private Athlete versDomaine(AthleteJpa ligne) {
        List<Seuil> lesSeuils = seuils.findByAthleteId(ligne.getId()).stream()
                .map(s -> new Seuil(s.getType(), s.getMin(), s.getMax()))
                .toList();
        List<Objectif> lesObjectifs = objectifs.findByAthleteIdOrderByEcheance(ligne.getId()).stream()
                .map(o -> Objectif.reconstituer(ObjectifId.de(o.getId()), o.getType(), o.getValeurCible(),
                        o.getEcheance(), o.isAtteint()))
                .toList();
        return Athlete.reconstituer(AthleteId.de(ligne.getId()), ligne.getNom(),
                EntraineurId.de(ligne.getEntraineurId()), lesSeuils, lesObjectifs);
    }
}
