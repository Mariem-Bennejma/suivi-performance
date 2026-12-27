// Accès à l'API REST du backend. Toutes les pages passent par ce module.

export class ErreurApi extends Error {
    constructor(message, statut) {
        super(message);
        this.statut = statut;
    }
}

async function appeler(methode, url, corps) {
    const options = { method: methode, headers: {} };
    if (corps !== undefined) {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(corps);
    }
    let reponse;
    try {
        reponse = await fetch(url, options);
    } catch (e) {
        throw new ErreurApi("Le serveur ne répond pas. L'application Spring Boot est-elle démarrée ?", 0);
    }
    if (reponse.status === 204) return null;
    const donnees = await reponse.json().catch(() => null);
    if (!reponse.ok) {
        // Format ProblemDetail renvoyé par GestionErreursApi
        let message = (donnees && (donnees.detail || donnees.title)) || `Erreur ${reponse.status}`;
        if (donnees && donnees.champs) {
            message += ' : ' + Object.entries(donnees.champs).map(([c, m]) => `${c} – ${m}`).join(', ');
        }
        throw new ErreurApi(message, reponse.status);
    }
    return donnees;
}

const get = (url) => appeler('GET', url);
const post = (url, corps) => appeler('POST', url, corps);
const put = (url, corps) => appeler('PUT', url, corps);
const patch = (url) => appeler('PATCH', url);

export const api = {
    // Entraîneurs
    entraineurs: () => get('/api/entraineurs'),
    inscrireEntraineur: (nom) => post('/api/entraineurs', { nom }),
    athletesDe: (eid) => get(`/api/entraineurs/${eid}/athletes`),
    analyse: (eid, aid) => get(`/api/entraineurs/${eid}/athletes/${aid}/analyse`),
    definirSeuil: (eid, aid, type, min, max) => put(`/api/entraineurs/${eid}/athletes/${aid}/seuils/${type}`, { min, max }),
    fixerObjectif: (eid, aid, type, valeurCible, echeance) =>
        post(`/api/entraineurs/${eid}/athletes/${aid}/objectifs`, { type, valeurCible, echeance }),

    // Athlètes
    athletes: () => get('/api/athletes'),
    inscrireAthlete: (nom, entraineurId) => post('/api/athletes', { nom, entraineurId }),
    athlete: (id) => get(`/api/athletes/${id}`),
    demarrerSeance: (id) => post(`/api/athletes/${id}/seances`),
    seanceEnCours: (id) => get(`/api/athletes/${id}/seances/en-cours`),
    terminerSeance: (id, sid) => post(`/api/athletes/${id}/seances/${sid}/terminer`),
    seance: (id, sid) => get(`/api/athletes/${id}/seances/${sid}`),
    historique: (id) => get(`/api/athletes/${id}/historique`),
    progression: (id) => get(`/api/athletes/${id}/progression`),
    alertes: (id, nonLues = false) => get(`/api/athletes/${id}/alertes?nonLues=${nonLues}`),
    marquerLue: (id, alerteId) => patch(`/api/athletes/${id}/alertes/${alerteId}/lue`),
    statistiques: (id) => get(`/api/athletes/${id}/statistiques`),
    parSemaine: (id) => get(`/api/athletes/${id}/statistiques/semaines`),

    // Capteur
    envoyerMesure: (sid, type, valeur) => post(`/api/capteur/seances/${sid}/mesures`, { type, valeur }),
};
