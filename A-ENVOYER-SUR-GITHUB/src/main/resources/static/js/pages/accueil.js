// Accueil : choisir son profil, inscrire un entraîneur ou un athlète.
import { api } from '../api.js';
import { esc } from '../format.js';
import { action, definirProfil, vide } from '../ui.js';

const initiales = (nom) => nom.split(/\s+/).map((m) => m[0] || '').join('').slice(0, 2).toUpperCase();

export async function accueil(app) {
    definirProfil('');
    const [athletes, entraineurs] = await Promise.all([api.athletes(), api.entraineurs()]);
    const nomEntraineur = Object.fromEntries(entraineurs.map((e) => [e.id, e.nom]));
    const nbAthletes = (id) => athletes.filter((a) => a.entraineurId === id).length;

    app.innerHTML = `
    <section class="hero">
        <h1>Suivi de la performance sportive</h1>
        <p>Distance, vitesse et fréquence cardiaque : suivez chaque séance en direct,
           le bilan, la progression vers les objectifs et les alertes de dépassement de seuil.</p>
    </section>

    <h2 class="titre-section">Qui êtes-vous ?</h2>
    <div class="grille-2">
        <section class="carte">
            <h3>Athlètes</h3>
            ${athletes.length ? `<ul class="profils">${athletes.map((a) => `
                <li><a class="profil" href="#/athlete/${esc(a.id)}">
                    <span class="avatar">${esc(initiales(a.nom))}</span>
                    <span><strong>${esc(a.nom)}</strong><small>Entraîneur : ${esc(nomEntraineur[a.entraineurId] || '?')}</small></span>
                    <span class="fleche" aria-hidden="true">→</span>
                </a></li>`).join('')}</ul>` : vide('Aucun athlète inscrit.')}
        </section>
        <section class="carte">
            <h3>Entraîneurs</h3>
            ${entraineurs.length ? `<ul class="profils">${entraineurs.map((e) => `
                <li><a class="profil" href="#/entraineur/${esc(e.id)}">
                    <span class="avatar avatar-entraineur">${esc(initiales(e.nom))}</span>
                    <span><strong>${esc(e.nom)}</strong><small>${nbAthletes(e.id)} athlète(s) suivi(s)</small></span>
                    <span class="fleche" aria-hidden="true">→</span>
                </a></li>`).join('')}</ul>` : vide('Aucun entraîneur inscrit.')}
        </section>
    </div>

    <h2 class="titre-section">Inscription</h2>
    <div class="grille-2">
        <section class="carte">
            <h3>Nouvel entraîneur</h3>
            <form id="f-entraineur" class="formulaire">
                <label>Nom complet <input name="nom" required maxlength="100" placeholder="ex. Nadia Kacem"></label>
                <button class="bouton" type="submit">Inscrire l'entraîneur</button>
            </form>
        </section>
        <section class="carte">
            <h3>Nouvel athlète</h3>
            <form id="f-athlete" class="formulaire">
                <label>Nom complet <input name="nom" required maxlength="100" placeholder="ex. Adam Rami"></label>
                <label>Entraîneur référent
                    <select name="entraineurId" required>
                        ${entraineurs.map((e) => `<option value="${esc(e.id)}">${esc(e.nom)}</option>`).join('')}
                    </select>
                </label>
                <button class="bouton" type="submit" ${entraineurs.length ? '' : 'disabled'}>Inscrire l'athlète</button>
            </form>
        </section>
    </div>`;

    app.querySelector('#f-entraineur').addEventListener('submit', async (ev) => {
        ev.preventDefault();
        const nom = ev.target.nom.value.trim();
        const ok = await action(ev.submitter, () => api.inscrireEntraineur(nom), `Entraîneur « ${nom} » inscrit.`);
        if (ok) accueil(app);
    });
    app.querySelector('#f-athlete').addEventListener('submit', async (ev) => {
        ev.preventDefault();
        const nom = ev.target.nom.value.trim();
        const ok = await action(ev.submitter, () => api.inscrireAthlete(nom, ev.target.entraineurId.value), `Athlète « ${nom} » inscrit.`);
        if (ok) accueil(app);
    });
}
