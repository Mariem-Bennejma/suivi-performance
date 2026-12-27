// Tableau de bord de l'entraîneur : ses athlètes, en direct.
import { api } from '../api.js';
import { esc } from '../format.js';
import { definirProfil, fil, tuile, vide } from '../ui.js';

export async function pageEntraineur(app, id) {
    const entraineurs = await api.entraineurs();
    const entraineur = entraineurs.find((e) => e.id === id);
    if (!entraineur) throw new Error('Entraîneur introuvable');
    definirProfil(`Entraîneur · ${entraineur.nom}`);

    app.innerHTML = `
    ${fil([['Accueil', '#/'], [entraineur.nom]])}
    <div class="entete-page">
        <div><h1>${esc(entraineur.nom)}</h1><p class="sous-titre">Vos athlètes, mis à jour en direct</p></div>
    </div>
    <div id="resume"></div>
    <section class="carte">
        <h2>Athlètes suivis</h2>
        <div id="liste"></div>
    </section>`;

    async function rafraichir() {
        const athletes = await api.athletesDe(id);
        const enSeance = athletes.filter((a) => a.enSeance).length;
        const alertes = athletes.reduce((t, a) => t + a.alertesNonLues, 0);
        app.querySelector('#resume').innerHTML = `<div class="tuiles">
            ${tuile('Athlètes suivis', String(athletes.length))}
            ${tuile('En séance maintenant', String(enSeance))}
            ${tuile('Alertes non lues', String(alertes), alertes ? 'à examiner' : 'tout va bien')}
        </div>`;
        app.querySelector('#liste').innerHTML = athletes.length ? `<div class="tableau-defilant"><table>
            <thead><tr><th>Athlète</th><th class="nb">Séances</th><th>État</th><th>Alertes non lues</th><th></th></tr></thead>
            <tbody>${athletes.map((a) => `<tr>
                <td><strong>${esc(a.nom)}</strong></td>
                <td class="nb">${a.nombreSeances}</td>
                <td>${a.enSeance ? '<span class="badge bon"><span class="point-direct"></span> En séance</span>' : '<span class="badge neutre">Au repos</span>'}</td>
                <td>${a.alertesNonLues ? `<span class="badge critique">${a.alertesNonLues}</span>` : '<span class="badge neutre">0</span>'}</td>
                <td><a class="petit-bouton" href="#/entraineur/${esc(id)}/athlete/${esc(a.id)}">Analyser →</a></td>
            </tr>`).join('')}</tbody></table></div>` : vide('Aucun athlète suivi. Inscrivez-en un depuis l\'accueil.');
    }

    await rafraichir();
    const minuterie = setInterval(() => rafraichir().catch(() => {}), 5000);
    return () => clearInterval(minuterie);
}
