// Tableau de bord de l'athlète : UC1 à UC6, avec la séance en direct.
import { api } from '../api.js';
import { esc } from '../format.js';
import { action, definirProfil, fil, notifier, optionsTypes } from '../ui.js';
import { blocProgression, graphiqueSemaines, listeAlertes, rendreDirect, tableauHistorique, tuilesStatistiques } from './commun.js';

const RAFRAICHISSEMENT_MS = 3000;

export async function pageAthlete(app, id) {
    let minuterie = null;
    let athlete = null;

    async function charger() {
        clearInterval(minuterie);
        const [a, entraineurs, stats, progression, alertes, historique, semaines, enCours] = await Promise.all([
            api.athlete(id), api.entraineurs(), api.statistiques(id), api.progression(id),
            api.alertes(id), api.historique(id), api.parSemaine(id), api.seanceEnCours(id),
        ]);
        athlete = a;
        const entraineur = entraineurs.find((e) => e.id === a.entraineurId);
        definirProfil(`Athlète · ${a.nom}`);

        app.innerHTML = `
        ${fil([['Accueil', '#/'], [a.nom]])}
        <div class="entete-page">
            <div>
                <h1>${esc(a.nom)}</h1>
                <p class="sous-titre">Entraîneur : ${esc(entraineur ? entraineur.nom : '?')}</p>
            </div>
            <span id="badge-alertes"></span>
        </div>

        <section id="bloc-seance"></section>

        ${tuilesStatistiques(stats)}

        <div class="grille-2">
            <section class="carte">
                <h2>Objectifs et progression</h2>
                ${blocProgression(progression)}
            </section>
            <section class="carte">
                <h2>Alertes</h2>
                <div id="liste-alertes"></div>
            </section>
        </div>

        <section class="carte">
            <h2>Distance par semaine</h2>
            <div class="zone-graphique" id="graphique-semaines"></div>
        </section>

        <section class="carte">
            <h2>Historique des séances</h2>
            ${tableauHistorique(historique, (s) => `#/athlete/${esc(id)}/seance/${esc(s.id)}`)}
        </section>`;

        afficherAlertes(alertes);
        graphiqueSemaines(app.querySelector('#graphique-semaines'), semaines);
        afficherSeance(enCours);
    }

    function afficherAlertes(alertes) {
        const nonLues = alertes.filter((x) => !x.lue).length;
        app.querySelector('#badge-alertes').innerHTML = nonLues
            ? `<span class="badge critique">${nonLues} alerte(s) non lue(s)</span>` : '<span class="badge bon">Aucune alerte non lue</span>';
        const zone = app.querySelector('#liste-alertes');
        zone.innerHTML = listeAlertes(alertes.slice(0, 8), true);
        zone.querySelectorAll('[data-lire]').forEach((b) => b.addEventListener('click', async () => {
            await action(b, () => api.marquerLue(id, b.dataset.lire), 'Alerte marquée comme lue.');
            afficherAlertes(await api.alertes(id));
        }));
    }

    function afficherSeance(enCours) {
        const bloc = app.querySelector('#bloc-seance');
        if (!enCours) {
            bloc.className = 'carte seance-libre';
            bloc.innerHTML = `
                <div>
                    <h2>Prêt pour une séance ?</h2>
                    <p class="sous-titre">Le capteur enverra automatiquement la distance, la vitesse et la fréquence cardiaque.</p>
                </div>
                <button class="bouton grand" id="btn-demarrer">▶ Démarrer une séance</button>`;
            bloc.querySelector('#btn-demarrer').addEventListener('click', async (ev) => {
                const s = await action(ev.currentTarget, () => api.demarrerSeance(id), 'Séance démarrée. Les mesures arrivent en direct.');
                if (s) charger();
            });
            return;
        }

        const seanceId = enCours.seance.id;
        bloc.className = 'carte seance-direct';
        bloc.innerHTML = `
            <div class="entete-carte">
                <h2>Séance en cours <span class="pastille-direct">En direct</span></h2>
                <button class="bouton danger" id="btn-terminer">■ Terminer la séance</button>
            </div>
            <div id="direct"></div>
            <form id="f-mesure" class="ligne-formulaire">
                <span class="sous-titre">Simuler le capteur :</span>
                <select name="type">${optionsTypes('FREQUENCE_CARDIAQUE')}</select>
                <input name="valeur" type="number" step="any" value="190" required aria-label="Valeur">
                <button class="petit-bouton" type="submit">Envoyer la mesure</button>
            </form>`;
        rendreDirect(bloc.querySelector('#direct'), enCours, athlete.seuils);

        bloc.querySelector('#btn-terminer').addEventListener('click', async (ev) => {
            const s = await action(ev.currentTarget, () => api.terminerSeance(id, seanceId), 'Séance terminée : le bilan est calculé.');
            if (s) location.hash = `#/athlete/${id}/seance/${seanceId}`;
        });
        bloc.querySelector('#f-mesure').addEventListener('submit', async (ev) => {
            ev.preventDefault();
            const f = ev.target;
            const r = await action(ev.submitter, () => api.envoyerMesure(seanceId, f.type.value, Number(f.valeur.value)));
            if (r) {
                notifier(r.alerteGeneree ? `Seuil dépassé : ${r.alerte.message}` : 'Mesure enregistrée.', r.alerteGeneree ? 'alerte' : 'succes');
                await rafraichir();
            }
        });

        // Mise à jour en direct (seulement les mesures et les alertes, pas le formulaire)
        minuterie = setInterval(rafraichir, RAFRAICHISSEMENT_MS);
    }

    async function rafraichir() {
        try {
            const [enCours, alertes] = await Promise.all([api.seanceEnCours(id), api.alertes(id)]);
            if (!enCours) { charger(); return; }       // terminée ailleurs
            const zone = app.querySelector('#direct');
            if (zone) rendreDirect(zone, enCours, athlete.seuils);
            afficherAlertes(alertes);
        } catch (e) {
            // serveur momentanément indisponible : on réessaiera au prochain tour
        }
    }

    await charger();
    return () => clearInterval(minuterie);
}
