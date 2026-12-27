// Blocs partagés par les pages Athlète et Entraîneur.
import { courbe, barres } from '../graphiques.js';
import { esc, valeur, nombre, date, dateHeure, duree, dureeMinutes, heure, typeDe } from '../format.js';
import { tuile, vide } from '../ui.js';

const LIBELLE_OBJECTIF = {
    DISTANCE: 'Distance sur une séance',
    VITESSE: 'Vitesse moyenne sur une séance',
    FREQUENCE_CARDIAQUE: 'Fréquence cardiaque moyenne',
};

export function tuilesStatistiques(s) {
    return `<div class="tuiles">
        ${tuile('Séances terminées', nombre(s.nombreSeances))}
        ${tuile('Distance cumulée', valeur('DISTANCE', s.distanceCumuleeKm))}
        ${tuile('Record de distance', valeur('DISTANCE', s.recordDistanceKm))}
        ${tuile('Record de vitesse moyenne', valeur('VITESSE', s.recordVitesseKmH))}
        ${tuile('Meilleure FC moyenne', s.meilleureFcMoyenne ? valeur('FREQUENCE_CARDIAQUE', s.meilleureFcMoyenne) : '—', 'la plus basse')}
        ${tuile("Temps d'entraînement", dureeMinutes(s.dureeTotaleMinutes))}
    </div>`;
}

export function blocProgression(progression) {
    if (!progression.length) return vide('Aucun objectif fixé pour le moment.');
    return progression.map((p) => {
        const sens = typeDe(p.type).code === 'FREQUENCE_CARDIAQUE' ? '≤' : '≥';
        return `<div class="objectif">
            <div class="objectif-haut">
                <strong>${esc(LIBELLE_OBJECTIF[p.type] || p.type)}</strong>
                ${p.atteint ? '<span class="badge bon">✓ Atteint</span>' : `<span class="pourcentage">${p.pourcentage} %</span>`}
            </div>
            <div class="jauge" role="meter" aria-valuemin="0" aria-valuemax="100" aria-valuenow="${p.pourcentage}">
                <div class="jauge-remplie ${p.atteint ? 'atteint' : ''}" style="width:${Math.max(2, p.pourcentage)}%"></div>
            </div>
            <div class="objectif-bas">
                <span>Meilleur : <b>${esc(valeur(p.type, p.meilleureValeur))}</b></span>
                <span>Cible ${sens} <b>${esc(valeur(p.type, p.valeurCible))}</b> · avant le ${esc(date(p.echeance))}</span>
            </div>
        </div>`;
    }).join('');
}

export function listeAlertes(alertes, avecBouton) {
    if (!alertes.length) return vide('Aucune alerte.');
    return `<ul class="alertes">${alertes.map((a) => `
        <li class="${a.lue ? 'lue' : 'non-lue'}">
            <span class="alerte-icone" aria-hidden="true">${a.lue ? '○' : '!'}</span>
            <div class="alerte-texte">
                <strong>${esc(typeDe(a.type).libelle)} : ${esc(valeur(a.type, a.valeur))}</strong>
                <small>Seuil autorisé ${esc(nombre(a.seuilMin))} – ${esc(valeur(a.type, a.seuilMax))} · ${esc(dateHeure(a.instant))}</small>
            </div>
            ${avecBouton && !a.lue ? `<button class="petit-bouton" data-lire="${esc(a.id)}">Marquer comme lue</button>` : ''}
            ${a.lue ? '<span class="badge neutre">Lue</span>' : ''}
        </li>`).join('')}</ul>`;
}

export function tableauHistorique(historique, lienBilan) {
    if (!historique.length) return vide('Aucune séance terminée.');
    return `<div class="tableau-defilant"><table>
        <thead><tr><th>Date</th><th>Durée</th><th class="nb">Distance</th><th class="nb">Vitesse moy.</th><th class="nb">FC moy.</th><th class="nb">FC max</th>${lienBilan ? '<th></th>' : ''}</tr></thead>
        <tbody>${historique.map((s) => `<tr>
            <td>${esc(dateHeure(s.debut))}</td>
            <td>${esc(duree(s.dureeSecondes))}</td>
            <td class="nb">${esc(valeur('DISTANCE', s.bilan?.distanceTotaleKm))}</td>
            <td class="nb">${esc(valeur('VITESSE', s.bilan?.vitesseMoyenneKmH))}</td>
            <td class="nb">${s.bilan?.fcMoyenne ? esc(valeur('FREQUENCE_CARDIAQUE', s.bilan.fcMoyenne)) : '—'}</td>
            <td class="nb">${s.bilan?.fcMax ? esc(valeur('FREQUENCE_CARDIAQUE', s.bilan.fcMax)) : '—'}</td>
            ${lienBilan ? `<td><a href="${lienBilan(s)}">Voir le bilan</a></td>` : ''}
        </tr>`).join('')}</tbody>
    </table></div>`;
}

/** Dernière valeur reçue d'un type dans une séance. */
export function derniere(mesures, type) {
    for (let i = mesures.length - 1; i >= 0; i--) if (mesures[i].type === type) return mesures[i];
    return null;
}

/** Points d'un type de mesure pour une courbe. */
export function pointsDe(mesures, type) {
    return mesures.filter((m) => m.type === type).map((m) => ({ x: new Date(m.instant).getTime(), y: m.valeur }));
}

export function referencesSeuil(seuils, type) {
    const s = seuils.find((x) => x.type === type);
    return s ? [{ valeur: s.max, libelle: `max ${nombre(s.max)}` }, { valeur: s.min, libelle: `min ${nombre(s.min)}` }] : [];
}

/** Bloc « en direct » : tuiles + courbe FC + dernières mesures. */
export function rendreDirect(conteneur, detail, seuils) {
    const m = detail.mesures;
    const fc = derniere(m, 'FREQUENCE_CARDIAQUE');
    const seuilFc = seuils.find((s) => s.type === 'FREQUENCE_CARDIAQUE');
    const fcHors = fc && seuilFc && (fc.valeur > seuilFc.max || fc.valeur < seuilFc.min);
    conteneur.innerHTML = `
        <div class="tuiles tuiles-direct">
            ${tuile('Durée', duree(detail.seance.dureeSecondes), `${detail.seance.nombreMesures} mesures reçues`)}
            ${tuile('Distance', valeur('DISTANCE', derniere(m, 'DISTANCE')?.valeur))}
            ${tuile('Vitesse', valeur('VITESSE', derniere(m, 'VITESSE')?.valeur))}
            <div class="tuile ${fcHors ? 'tuile-alerte' : ''}">
                <span class="tuile-libelle">Fréquence cardiaque</span>
                <strong class="tuile-valeur">${esc(valeur('FREQUENCE_CARDIAQUE', fc?.valeur))}</strong>
                <span class="tuile-detail">${fcHors ? '⚠ hors du seuil' : seuilFc ? `seuil ${nombre(seuilFc.min)} – ${nombre(seuilFc.max)} bpm` : 'aucun seuil'}</span>
            </div>
        </div>
        <h3 class="titre-graphique">Fréquence cardiaque pendant la séance</h3>
        <div class="zone-graphique" data-graphique="fc"></div>
        <h3 class="titre-graphique">Dernières mesures du capteur</h3>
        ${m.length ? `<table class="compact"><thead><tr><th>Heure</th><th>Type de métrique</th><th class="nb">Valeur</th></tr></thead><tbody>
            ${m.slice(-6).reverse().map((x) => `<tr><td>${esc(heure(x.instant))}</td><td>${esc(typeDe(x.type).libelle)}</td><td class="nb">${esc(valeur(x.type, x.valeur))}</td></tr>`).join('')}
        </tbody></table>` : vide('En attente des premières mesures du capteur…')}`;
    courbe(conteneur.querySelector('[data-graphique="fc"]'), pointsDe(m, 'FREQUENCE_CARDIAQUE'), {
        unite: 'bpm', decimales: 0, formatX: (x) => heure(x), references: referencesSeuil(seuils, 'FREQUENCE_CARDIAQUE'),
        titre: 'Fréquence cardiaque pendant la séance',
    });
}

export function graphiqueSemaines(conteneur, semaines) {
    barres(conteneur, semaines.map((s) => ({
        libelle: s.semaine.replace(/^\d{4}-/, ''),
        valeur: s.distanceKm,
        detail: `Semaine ${s.semaine} · ${s.nombreSeances} séance(s) · ${nombre(s.vitesseMoyenneKmH, 1)} km/h`,
    })), { unite: 'km', decimales: 1, titre: 'Distance par semaine' });
}

export { courbe, barres };
