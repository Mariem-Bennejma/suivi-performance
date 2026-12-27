// Graphiques SVG faits à la main (aucune bibliothèque) :
//  - courbe() : une série dans le temps (fréquence cardiaque, vitesse, distance), avec seuils ;
//  - barres() : une valeur par catégorie (distance par semaine, par séance).
// Une seule série par graphique : le titre de la carte la nomme, pas besoin de légende.
// Survol : réticule + infobulle sur la courbe, infobulle par barre. Les valeurs restent
// lisibles sans survol dans les tableaux de la page.

import { nombre } from './format.js';

const NS = 'http://www.w3.org/2000/svg';
const HAUTEUR = 230;
const MARGE = { haut: 30, droite: 60, bas: 28, gauche: 46 };

function el(tag, attributs = {}, parent = null) {
    const e = document.createElementNS(NS, tag);
    for (const [k, v] of Object.entries(attributs)) e.setAttribute(k, v);
    if (parent) parent.appendChild(e);
    return e;
}

function texte(parent, x, y, contenu, attributs = {}) {
    const t = el('text', { x, y, ...attributs }, parent);
    t.textContent = contenu;
    return t;
}

/** Graduations « rondes » entre min et max. */
function graduations(min, max, nombreVoulu = 4) {
    if (min === max) { min -= 1; max += 1; }
    const brut = (max - min) / nombreVoulu;
    const puissance = Math.pow(10, Math.floor(Math.log10(brut)));
    const pas = [1, 2, 2.5, 5, 10].map((m) => m * puissance).find((p) => p >= brut) || brut;
    const debut = Math.floor(min / pas) * pas;
    const fin = Math.ceil(max / pas) * pas;
    const ticks = [];
    for (let v = debut; v <= fin + pas / 2; v += pas) ticks.push(Math.round(v * 1e6) / 1e6);
    return { ticks, min: debut, max: fin };
}

const infobulle = () => document.getElementById('infobulle');

function montrerInfobulle(evenement, valeurTexte, libelleTexte) {
    const b = infobulle();
    b.replaceChildren();
    const v = document.createElement('strong');
    v.textContent = valeurTexte;
    const l = document.createElement('span');
    l.textContent = libelleTexte;
    b.append(v, l);
    b.hidden = false;
    const largeur = b.offsetWidth;
    let x = evenement.clientX + 14;
    if (x + largeur > window.innerWidth - 8) x = evenement.clientX - largeur - 14;
    b.style.left = `${x}px`;
    b.style.top = `${evenement.clientY - 12}px`;
}

function cacherInfobulle() {
    infobulle().hidden = true;
}
window.addEventListener('scroll', cacherInfobulle, { passive: true });

function messageVide(conteneur, message) {
    conteneur.innerHTML = '';
    const p = document.createElement('p');
    p.className = 'vide graphique-vide';
    p.textContent = message;
    conteneur.appendChild(p);
}

/**
 * Courbe d'une série dans le temps.
 * @param points    [{ x: horodatage (ms), y: nombre }]
 * @param options   { unite, decimales, formatX(ms) -> texte, references: [{ valeur, libelle }] }
 */
export function courbe(conteneur, points, options = {}) {
    const { unite = '', decimales = 0, formatX = String, references = [] } = options;
    if (points.length < 2) {
        messageVide(conteneur, 'Pas encore assez de mesures pour tracer la courbe.');
        return;
    }
    cacherInfobulle();
    const largeur = Math.max(conteneur.clientWidth || 600, 320);
    conteneur.innerHTML = '';
    const svg = el('svg', { viewBox: `0 0 ${largeur} ${HAUTEUR}`, class: 'graphique', role: 'img' }, conteneur);
    el('title', {}, svg).textContent = options.titre || 'Courbe';

    const xs = points.map((p) => p.x);
    const ys = points.map((p) => p.y).concat(references.map((r) => r.valeur));
    const xMin = Math.min(...xs), xMax = Math.max(...xs);
    const g = graduations(Math.min(...ys), Math.max(...ys));
    const lx = (x) => MARGE.gauche + ((x - xMin) / (xMax - xMin || 1)) * (largeur - MARGE.gauche - MARGE.droite);
    const ly = (y) => MARGE.haut + (1 - (y - g.min) / (g.max - g.min || 1)) * (HAUTEUR - MARGE.haut - MARGE.bas);

    // Grille horizontale et axe Y
    for (const t of g.ticks) {
        el('line', { x1: MARGE.gauche, x2: largeur - MARGE.droite, y1: ly(t), y2: ly(t), class: 'grille' }, svg);
        texte(svg, MARGE.gauche - 8, ly(t) + 4, nombre(t, t % 1 ? 1 : 0), { class: 'axe', 'text-anchor': 'end' });
    }
    if (unite) texte(svg, MARGE.gauche - 8, 12, unite, { class: 'axe', 'text-anchor': 'end' });

    // Axe X : 4 repères
    for (let i = 0; i < 4; i++) {
        const x = xMin + ((xMax - xMin) * i) / 3;
        texte(svg, lx(x), HAUTEUR - 8, formatX(x), { class: 'axe', 'text-anchor': i === 0 ? 'start' : i === 3 ? 'end' : 'middle' });
    }

    // Lignes de référence (seuils)
    for (const r of references) {
        el('line', { x1: MARGE.gauche, x2: largeur - MARGE.droite, y1: ly(r.valeur), y2: ly(r.valeur), class: 'reference' }, svg);
        texte(svg, largeur - MARGE.droite + 6, ly(r.valeur) + 4, r.libelle, { class: 'axe reference-texte' });
    }

    // Aire (voile léger) puis ligne de 2 px
    const chemin = points.map((p, i) => `${i ? 'L' : 'M'}${lx(p.x).toFixed(1)},${ly(p.y).toFixed(1)}`).join('');
    const bas = ly(g.min).toFixed(1);
    el('path', { d: `${chemin}L${lx(xMax).toFixed(1)},${bas}L${lx(xMin).toFixed(1)},${bas}Z`, class: 'aire' }, svg);
    el('path', { d: chemin, class: 'ligne' }, svg);

    // Dernier point mis en valeur, avec sa valeur (étiquette sélective)
    const dernier = points[points.length - 1];
    el('circle', { cx: lx(dernier.x), cy: ly(dernier.y), r: 4.5, class: 'point' }, svg);
    texte(svg, lx(dernier.x) - 6, ly(dernier.y) - 10, nombre(dernier.y, decimales), { class: 'etiquette', 'text-anchor': 'end' });

    // Survol : réticule qui suit la souris et s'accroche au point le plus proche
    const reticule = el('line', { y1: MARGE.haut, y2: HAUTEUR - MARGE.bas, class: 'reticule', visibility: 'hidden' }, svg);
    const marque = el('circle', { r: 4.5, class: 'point', visibility: 'hidden' }, svg);
    const zone = el('rect', { x: MARGE.gauche, y: 0, width: largeur - MARGE.gauche - MARGE.droite, height: HAUTEUR, class: 'zone-survol' }, svg);
    zone.addEventListener('pointermove', (e) => {
        const rect = svg.getBoundingClientRect();
        const xSvg = ((e.clientX - rect.left) / rect.width) * largeur;
        let proche = points[0];
        for (const p of points) if (Math.abs(lx(p.x) - xSvg) < Math.abs(lx(proche.x) - xSvg)) proche = p;
        reticule.setAttribute('x1', lx(proche.x));
        reticule.setAttribute('x2', lx(proche.x));
        marque.setAttribute('cx', lx(proche.x));
        marque.setAttribute('cy', ly(proche.y));
        reticule.setAttribute('visibility', 'visible');
        marque.setAttribute('visibility', 'visible');
        montrerInfobulle(e, `${nombre(proche.y, decimales)} ${unite}`, formatX(proche.x));
    });
    zone.addEventListener('pointerleave', () => {
        reticule.setAttribute('visibility', 'hidden');
        marque.setAttribute('visibility', 'hidden');
        cacherInfobulle();
    });
}

/**
 * Barres verticales.
 * @param elements [{ libelle, valeur, detail }]
 */
export function barres(conteneur, elements, options = {}) {
    const { unite = '', decimales = 1 } = options;
    if (!elements.length) {
        messageVide(conteneur, 'Aucune donnée pour le moment.');
        return;
    }
    cacherInfobulle();
    const largeur = Math.max(conteneur.clientWidth || 600, 320);
    conteneur.innerHTML = '';
    const svg = el('svg', { viewBox: `0 0 ${largeur} ${HAUTEUR}`, class: 'graphique', role: 'img' }, conteneur);
    el('title', {}, svg).textContent = options.titre || 'Barres';

    const droite = 16;
    const g = graduations(0, Math.max(...elements.map((e) => e.valeur)));
    const ly = (y) => MARGE.haut + (1 - y / (g.max || 1)) * (HAUTEUR - MARGE.haut - MARGE.bas);
    const bande = (largeur - MARGE.gauche - droite) / elements.length;
    const epaisseur = Math.min(24, bande * 0.6);

    for (const t of g.ticks) {
        el('line', { x1: MARGE.gauche, x2: largeur - droite, y1: ly(t), y2: ly(t), class: 'grille' }, svg);
        texte(svg, MARGE.gauche - 8, ly(t) + 4, nombre(t, t % 1 ? 1 : 0), { class: 'axe', 'text-anchor': 'end' });
    }
    if (unite) texte(svg, MARGE.gauche - 8, 12, unite, { class: 'axe', 'text-anchor': 'end' });

    const pasEtiquette = Math.ceil(elements.length / Math.max(1, Math.floor(largeur / 70)));
    elements.forEach((e, i) => {
        const cx = MARGE.gauche + bande * i + bande / 2;
        const x = cx - epaisseur / 2;
        const yHaut = ly(e.valeur);
        const yBas = ly(0);
        const r = Math.min(4, (yBas - yHaut) / 2, epaisseur / 2);
        // Coins arrondis en haut seulement, base droite sur la ligne de base
        const d = `M${x},${yBas}V${yHaut + r}Q${x},${yHaut} ${x + r},${yHaut}H${x + epaisseur - r}`
            + `Q${x + epaisseur},${yHaut} ${x + epaisseur},${yHaut + r}V${yBas}Z`;
        const barre = el('path', { d, class: 'barre' }, svg);
        if (elements.length <= 12) {
            texte(svg, cx, yHaut - 6, nombre(e.valeur, decimales), { class: 'etiquette', 'text-anchor': 'middle' });
        }
        if (i % pasEtiquette === 0) {
            texte(svg, cx, HAUTEUR - 8, e.libelle, { class: 'axe', 'text-anchor': 'middle' });
        }
        // Zone de survol plus large que la barre
        const zone = el('rect', { x: MARGE.gauche + bande * i, y: MARGE.haut, width: bande, height: yBas - MARGE.haut, class: 'zone-survol' }, svg);
        zone.addEventListener('pointermove', (ev) => {
            barre.classList.add('survol');
            montrerInfobulle(ev, `${nombre(e.valeur, decimales)} ${unite}`, e.detail || e.libelle);
        });
        zone.addEventListener('pointerleave', () => {
            barre.classList.remove('survol');
            cacherInfobulle();
        });
    });
}
