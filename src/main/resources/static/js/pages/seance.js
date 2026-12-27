// UC3 – Bilan d'une séance : chiffres clés, courbes et tableau de toutes les mesures.
import { api } from '../api.js';
import { courbe } from '../graphiques.js';
import { esc, valeur, dateHeure, duree, heure } from '../format.js';
import { definirProfil, fil, tuile, vide } from '../ui.js';
import { pointsDe, referencesSeuil } from './commun.js';

export async function pageSeance(app, id, seanceId) {
    const [athlete, detail] = await Promise.all([api.athlete(id), api.seance(id, seanceId)]);
    const s = detail.seance;
    const b = s.bilan;
    definirProfil(`Athlète · ${athlete.nom}`);

    // Les mesures envoyées au même instant forment une ligne (distance, vitesse, FC)
    const lignes = new Map();
    for (const m of detail.mesures) {
        if (!lignes.has(m.instant)) lignes.set(m.instant, {});
        lignes.get(m.instant)[m.type] = m.valeur;
    }
    const seuilFc = athlete.seuils.find((x) => x.type === 'FREQUENCE_CARDIAQUE');
    const hors = (v) => seuilFc && v !== undefined && (v > seuilFc.max || v < seuilFc.min);

    app.innerHTML = `
    ${fil([['Accueil', '#/'], [athlete.nom, `#/athlete/${esc(id)}`], ['Bilan de séance']])}
    <div class="entete-page">
        <div>
            <h1>Bilan de séance</h1>
            <p class="sous-titre">${esc(dateHeure(s.debut))} · durée ${esc(duree(s.dureeSecondes))} · ${s.nombreMesures} mesures</p>
        </div>
        <span class="badge ${s.statut === 'TERMINEE' ? 'neutre' : 'bon'}">${s.statut === 'TERMINEE' ? 'Terminée' : 'En cours'}</span>
    </div>

    ${b ? `<div class="tuiles">
        ${tuile('Distance totale', valeur('DISTANCE', b.distanceTotaleKm))}
        ${tuile('Vitesse moyenne', valeur('VITESSE', b.vitesseMoyenneKmH), 'distance ÷ durée')}
        ${tuile('Fréquence cardiaque moyenne', b.fcMoyenne ? valeur('FREQUENCE_CARDIAQUE', b.fcMoyenne) : '—')}
        ${tuile('Fréquence cardiaque max', b.fcMax ? valeur('FREQUENCE_CARDIAQUE', b.fcMax) : '—')}
    </div>` : `<section class="carte"><p>La séance est encore en cours : le bilan sera calculé à la fin.
        <a href="#/athlete/${esc(id)}">Retour à la séance</a></p></section>`}

    <section class="carte">
        <h2>Fréquence cardiaque</h2>
        <div class="zone-graphique" id="g-fc"></div>
    </section>
    <div class="grille-2">
        <section class="carte"><h2>Vitesse</h2><div class="zone-graphique" id="g-vitesse"></div></section>
        <section class="carte"><h2>Distance parcourue</h2><div class="zone-graphique" id="g-distance"></div></section>
    </div>

    <section class="carte">
        <h2>Toutes les mesures</h2>
        ${lignes.size ? `<div class="tableau-defilant hauteur-max"><table>
            <thead><tr><th>Heure</th><th class="nb">Distance</th><th class="nb">Vitesse</th><th class="nb">Fréquence cardiaque</th></tr></thead>
            <tbody>${[...lignes.entries()].map(([instant, v]) => `<tr>
                <td>${esc(heure(instant))}</td>
                <td class="nb">${esc(valeur('DISTANCE', v.DISTANCE))}</td>
                <td class="nb">${esc(valeur('VITESSE', v.VITESSE))}</td>
                <td class="nb">${esc(valeur('FREQUENCE_CARDIAQUE', v.FREQUENCE_CARDIAQUE))}${hors(v.FREQUENCE_CARDIAQUE) ? ' <span class="badge critique">hors seuil</span>' : ''}</td>
            </tr>`).join('')}</tbody>
        </table></div>` : vide('Aucune mesure.')}
    </section>`;

    const fx = (x) => heure(x);
    courbe(app.querySelector('#g-fc'), pointsDe(detail.mesures, 'FREQUENCE_CARDIAQUE'),
        { unite: 'bpm', decimales: 0, formatX: fx, references: referencesSeuil(athlete.seuils, 'FREQUENCE_CARDIAQUE'), titre: 'Fréquence cardiaque' });
    courbe(app.querySelector('#g-vitesse'), pointsDe(detail.mesures, 'VITESSE'),
        { unite: 'km/h', decimales: 1, formatX: fx, references: referencesSeuil(athlete.seuils, 'VITESSE'), titre: 'Vitesse' });
    courbe(app.querySelector('#g-distance'), pointsDe(detail.mesures, 'DISTANCE'),
        { unite: 'km', decimales: 2, formatX: fx, titre: 'Distance parcourue' });
}
