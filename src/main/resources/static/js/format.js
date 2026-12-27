// Mise en forme des valeurs pour l'affichage.

export const TYPES = [
    { code: 'DISTANCE', libelle: 'Distance', unite: 'km', decimales: 2 },
    { code: 'VITESSE', libelle: 'Vitesse', unite: 'km/h', decimales: 1 },
    { code: 'FREQUENCE_CARDIAQUE', libelle: 'Fréquence cardiaque', unite: 'bpm', decimales: 0 },
];

export const typeDe = (code) => TYPES.find((t) => t.code === code) || { libelle: code, unite: '', decimales: 1 };

const nombreFr = (v, decimales) =>
    new Intl.NumberFormat('fr-FR', { minimumFractionDigits: decimales, maximumFractionDigits: decimales }).format(v);

export function nombre(v, decimales = 0) {
    if (v === null || v === undefined || Number.isNaN(v)) return '—';
    return nombreFr(v, decimales);
}

export function valeur(type, v) {
    if (v === null || v === undefined) return '—';
    const t = typeDe(type);
    return `${nombreFr(v, t.decimales)} ${t.unite}`;
}

const fmtDateHeure = new Intl.DateTimeFormat('fr-FR', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' });
const fmtDate = new Intl.DateTimeFormat('fr-FR', { day: '2-digit', month: 'long', year: 'numeric' });
const fmtJour = new Intl.DateTimeFormat('fr-FR', { day: '2-digit', month: 'short' });
const fmtHeure = new Intl.DateTimeFormat('fr-FR', { hour: '2-digit', minute: '2-digit', second: '2-digit' });

export const dateHeure = (iso) => (iso ? fmtDateHeure.format(new Date(iso)) : '—');
export const date = (iso) => (iso ? fmtDate.format(new Date(iso)) : '—');
export const jour = (iso) => (iso ? fmtJour.format(new Date(iso)) : '—');
export const heure = (iso) => (iso ? fmtHeure.format(new Date(iso)) : '—');

export function duree(secondes) {
    const s = Math.max(0, Math.round(secondes || 0));
    if (s < 60) return `${s} s`;
    const min = Math.floor(s / 60);
    if (min < 60) return s % 60 && min < 10 ? `${min} min ${String(s % 60).padStart(2, '0')} s` : `${min} min`;
    return `${Math.floor(min / 60)} h ${String(min % 60).padStart(2, '0')}`;
}

export function dureeMinutes(minutes) {
    const m = Math.round(minutes || 0);
    return m < 60 ? `${m} min` : `${Math.floor(m / 60)} h ${String(m % 60).padStart(2, '0')}`;
}

/** Échappe le texte venant de l'API avant de l'insérer dans du HTML. */
export function esc(texte) {
    return String(texte ?? '')
        .replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;').replaceAll("'", '&#39;');
}

export const aujourdhuiPlus = (jours) => {
    const d = new Date();
    d.setDate(d.getDate() + jours);
    return d.toISOString().slice(0, 10);
};
