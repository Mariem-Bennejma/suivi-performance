// Point d'entrée : un petit routeur basé sur l'adresse (#/...).
import { accueil } from './pages/accueil.js';
import { pageAthlete } from './pages/athlete.js';
import { pageSeance } from './pages/seance.js';
import { pageEntraineur } from './pages/entraineur.js';
import { pageAnalyse } from './pages/analyse.js';
import { esc } from './format.js';
import { definirProfil } from './ui.js';

const ID = '([0-9a-fA-F-]{36})';
const routes = [
    [new RegExp('^#/?$'), accueil],
    [new RegExp(`^#/athlete/${ID}$`), pageAthlete],
    [new RegExp(`^#/athlete/${ID}/seance/${ID}$`), pageSeance],
    [new RegExp(`^#/entraineur/${ID}$`), pageEntraineur],
    [new RegExp(`^#/entraineur/${ID}/athlete/${ID}$`), pageAnalyse],
];

let nettoyer = null;   // chaque page peut renvoyer une fonction qui arrête ses mises à jour en direct

async function naviguer() {
    if (nettoyer) { nettoyer(); nettoyer = null; }
    document.getElementById('infobulle').hidden = true;
    const app = document.getElementById('app');
    const adresse = location.hash || '#/';
    const route = routes.find(([motif]) => motif.test(adresse));
    if (!route) { location.hash = '#/'; return; }
    const parametres = adresse.match(route[0]).slice(1);
    app.innerHTML = '<p class="chargement">Chargement…</p>';
    window.scrollTo(0, 0);
    try {
        nettoyer = (await route[1](app, ...parametres)) || null;
    } catch (e) {
        definirProfil('');
        app.innerHTML = `<section class="carte erreur-page">
            <h1>Impossible d'afficher la page</h1>
            <p>${esc(e.message)}</p>
            <a class="bouton" href="#/">Retour à l'accueil</a>
        </section>`;
    }
}

window.addEventListener('hashchange', naviguer);
naviguer();
