// Analyse d'un athlète par son entraîneur : UC7, UC8, UC9, UC10.
import { api } from '../api.js';
import { esc, valeur, nombre, jour, aujourdhuiPlus, typeDe } from '../format.js';
import { action, definirProfil, fil, optionsTypes, vide } from '../ui.js';
import { courbe, barres } from '../graphiques.js';
import { blocProgression, graphiqueSemaines, listeAlertes, rendreDirect, tableauHistorique, tuilesStatistiques } from './commun.js';

export async function pageAnalyse(app, eid, aid) {
    let minuterie = null;

    async function charger() {
        clearInterval(minuterie);
        const [analyse, stats, semaines, entraineurs] = await Promise.all([
            api.analyse(eid, aid), api.statistiques(aid), api.parSemaine(aid), api.entraineurs(),
        ]);
        const a = analyse.athlete;
        const entraineur = entraineurs.find((e) => e.id === eid);
        definirProfil(`Entraîneur · ${entraineur ? entraineur.nom : ''}`);
        const chronologique = [...analyse.historique].reverse().slice(-12);

        app.innerHTML = `
        ${fil([['Accueil', '#/'], [entraineur ? entraineur.nom : 'Entraîneur', `#/entraineur/${esc(eid)}`], [a.nom]])}
        <div class="entete-page">
            <div><h1>Analyse de ${esc(a.nom)}</h1><p class="sous-titre">Historique, progression, seuils et objectifs</p></div>
            ${analyse.alertesNonLues.length ? `<span class="badge critique">${analyse.alertesNonLues.length} alerte(s) non lue(s)</span>` : '<span class="badge bon">Aucune alerte non lue</span>'}
        </div>

        ${analyse.seanceEnCours ? `<section class="carte seance-direct">
            <div class="entete-carte"><h2>${esc(a.nom)} est en séance <span class="pastille-direct">En direct</span></h2></div>
            <div id="direct"></div>
        </section>` : ''}

        ${tuilesStatistiques(stats)}

        <div class="grille-2">
            <section class="carte"><h2>Progression vers les objectifs</h2>${blocProgression(analyse.progression)}</section>
            <section class="carte"><h2>Alertes non lues</h2>${listeAlertes(analyse.alertesNonLues.slice(0, 8), false)}</section>
        </div>

        <div class="grille-2">
            <section class="carte"><h2>Distance par séance</h2><div class="zone-graphique" id="g-distance"></div></section>
            <section class="carte"><h2>Fréquence cardiaque moyenne par séance</h2><div class="zone-graphique" id="g-fc"></div></section>
        </div>

        <div class="grille-2">
            <section class="carte">
                <h2>Seuils d'alerte</h2>
                ${a.seuils.length ? `<table class="compact"><thead><tr><th>Type de métrique</th><th class="nb">Min</th><th class="nb">Max</th></tr></thead><tbody>
                    ${a.seuils.map((s) => `<tr><td>${esc(typeDe(s.type).libelle)}</td><td class="nb">${esc(valeur(s.type, s.min))}</td><td class="nb">${esc(valeur(s.type, s.max))}</td></tr>`).join('')}
                </tbody></table>` : vide('Aucun seuil défini.')}
                <h3>Définir un seuil</h3>
                <form id="f-seuil" class="formulaire colonnes-3">
                    <label>Type de métrique <select name="type">${optionsTypes('FREQUENCE_CARDIAQUE')}</select></label>
                    <label>Minimum <input name="min" type="number" step="any" required></label>
                    <label>Maximum <input name="max" type="number" step="any" required></label>
                    <button class="bouton" type="submit">Enregistrer le seuil</button>
                </form>
                <p class="aide">Un nouveau seuil remplace l'ancien du même type. Une alerte est créée dès qu'une mesure sort de cette plage.</p>
            </section>
            <section class="carte">
                <h2>Définir un objectif</h2>
                <form id="f-objectif" class="formulaire colonnes-3">
                    <label>Type de métrique <select name="type">${optionsTypes('DISTANCE')}</select></label>
                    <label>Valeur cible <input name="valeurCible" type="number" step="any" min="0" required></label>
                    <label>Échéance <input name="echeance" type="date" min="${aujourdhuiPlus(1)}" value="${aujourdhuiPlus(30)}" required></label>
                    <button class="bouton" type="submit">Enregistrer l'objectif</button>
                </form>
                <p class="aide">Distance et vitesse : atteindre au moins la cible sur une séance.
                   Fréquence cardiaque : faire descendre la FC moyenne d'une séance jusqu'à la cible.</p>
            </section>
        </div>

        <section class="carte"><h2>Distance par semaine</h2><div class="zone-graphique" id="g-semaines"></div></section>
        <section class="carte"><h2>Historique des séances</h2>${tableauHistorique(analyse.historique, null)}</section>`;

        barres(app.querySelector('#g-distance'), chronologique.map((s) => ({
            libelle: jour(s.debut), valeur: s.bilan?.distanceTotaleKm || 0,
            detail: `${jour(s.debut)} · ${valeur('VITESSE', s.bilan?.vitesseMoyenneKmH)}`,
        })), { unite: 'km', decimales: 1, titre: 'Distance par séance' });
        courbe(app.querySelector('#g-fc'), chronologique.filter((s) => s.bilan?.fcMoyenne).map((s) => ({
            x: new Date(s.debut).getTime(), y: s.bilan.fcMoyenne,
        })), { unite: 'bpm', decimales: 0, formatX: (x) => jour(x), titre: 'FC moyenne par séance' });
        graphiqueSemaines(app.querySelector('#g-semaines'), semaines);

        // Préremplir le seuil existant quand on choisit un type
        const fSeuil = app.querySelector('#f-seuil');
        const preremplir = () => {
            const s = a.seuils.find((x) => x.type === fSeuil.type.value);
            fSeuil.min.value = s ? s.min : '';
            fSeuil.max.value = s ? s.max : '';
        };
        fSeuil.type.addEventListener('change', preremplir);
        preremplir();

        fSeuil.addEventListener('submit', async (ev) => {
            ev.preventDefault();
            const ok = await action(ev.submitter, () => api.definirSeuil(eid, aid, fSeuil.type.value,
                Number(fSeuil.min.value), Number(fSeuil.max.value)), 'Seuil enregistré.');
            if (ok) charger();
        });
        const fObj = app.querySelector('#f-objectif');
        fObj.addEventListener('submit', async (ev) => {
            ev.preventDefault();
            const ok = await action(ev.submitter, () => api.fixerObjectif(eid, aid, fObj.type.value,
                Number(fObj.valeurCible.value), fObj.echeance.value), 'Objectif enregistré.');
            if (ok) charger();
        });

        if (analyse.seanceEnCours) {
            rendreDirect(app.querySelector('#direct'), analyse.seanceEnCours, a.seuils);
            minuterie = setInterval(async () => {
                try {
                    const enCours = await api.seanceEnCours(aid);
                    if (!enCours) { charger(); return; }
                    rendreDirect(app.querySelector('#direct'), enCours, a.seuils);
                } catch (e) { /* on réessaiera */ }
            }, 3000);
        }
    }

    await charger();
    return () => clearInterval(minuterie);
}
