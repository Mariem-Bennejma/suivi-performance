// Petits éléments d'interface réutilisés par toutes les pages.
import { esc, TYPES } from './format.js';

export function notifier(message, type = 'succes') {
    const zone = document.getElementById('notifications');
    const n = document.createElement('div');
    n.className = `notification ${type}`;
    n.setAttribute('role', type === 'erreur' ? 'alert' : 'status');
    n.textContent = message;
    zone.appendChild(n);
    setTimeout(() => n.classList.add('sortie'), 4200);
    setTimeout(() => n.remove(), 4700);
}

/** Exécute une action ; affiche le message de succès ou l'erreur de l'API. */
export async function action(bouton, fn, succes) {
    if (bouton) bouton.disabled = true;
    try {
        const r = await fn();
        if (succes) notifier(succes);
        return r;
    } catch (e) {
        notifier(e.message, 'erreur');
        return undefined;
    } finally {
        if (bouton) bouton.disabled = false;
    }
}

export function tuile(libelle, valeur, detail = '') {
    return `<div class="tuile">
        <span class="tuile-libelle">${esc(libelle)}</span>
        <strong class="tuile-valeur">${esc(valeur)}</strong>
        ${detail ? `<span class="tuile-detail">${esc(detail)}</span>` : ''}
    </div>`;
}

export function optionsTypes(selectionne = '') {
    return TYPES.map((t) => `<option value="${t.code}" ${t.code === selectionne ? 'selected' : ''}>${esc(t.libelle)} (${esc(t.unite)})</option>`).join('');
}

export function vide(message) {
    return `<p class="vide">${esc(message)}</p>`;
}

export function fil(elements) {
    return `<nav class="fil" aria-label="Fil d'Ariane">${elements
        .map(([texte, lien]) => (lien ? `<a href="${lien}">${esc(texte)}</a>` : `<span>${esc(texte)}</span>`))
        .join('<span class="sep">›</span>')}</nav>`;
}

export function definirProfil(texte) {
    document.getElementById('profil-actif').textContent = texte || '';
}
