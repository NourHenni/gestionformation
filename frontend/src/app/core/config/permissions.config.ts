// ─── AUTO-GÉNÉRÉ — ne pas modifier manuellement
// Source unique des permissions — miroir des @PreAuthorize backend

export const ENTITY_PERMISSIONS: Record<string, Record<string, string[]>> = {

  Formateur: {
    GET:     ['ADMIN', 'FORMATEUR'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  FormateurInterne: {
    GET:     ['ADMIN', 'FORMATEUR'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  FormateurExterne: {
    GET:     ['ADMIN', 'FORMATEUR'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  Etudiant: {
    GET:     ['ADMIN', 'ETUDIANT', 'FORMATEUR'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  Formation: {
    GET:     ['ADMIN', 'ETUDIANT', 'FORMATEUR'],
    POST:    ['ADMIN', 'FORMATEUR'],
    PUT:     ['ADMIN', 'FORMATEUR'],
    DELETE:  ['ADMIN', 'FORMATEUR'],
  },

  Session: {
    GET:     ['ADMIN', 'ETUDIANT', 'FORMATEUR'],
    POST:    ['ADMIN', 'FORMATEUR'],
    PUT:     ['ADMIN', 'FORMATEUR'],
    DELETE:  ['ADMIN', 'FORMATEUR'],
  },

  Salle: {
    GET:     ['ADMIN', 'FORMATEUR'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  Batiment: {
    GET:     ['ADMIN', 'FORMATEUR'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  Inscription: {
    GET:     ['ADMIN', 'ETUDIANT', 'FORMATEUR'],
    POST:    ['ADMIN', 'ETUDIANT'],
    PUT:     ['ADMIN', 'ETUDIANT'],
    DELETE:  ['ADMIN', 'ETUDIANT'],
  },

  Evaluation: {
    GET:     ['ADMIN', 'ETUDIANT', 'FORMATEUR'],
    POST:    ['ADMIN', 'FORMATEUR'],
    PUT:     ['ADMIN', 'FORMATEUR'],
    DELETE:  ['ADMIN', 'FORMATEUR'],
  },

  Certificat: {
    GET:     ['ADMIN', 'ETUDIANT', 'FORMATEUR'],
    POST:    ['ADMIN', 'FORMATEUR'],
    PUT:     ['ADMIN', 'FORMATEUR'],
    DELETE:  ['ADMIN', 'FORMATEUR'],
  },

  Paiement: {
    GET:     ['ADMIN', 'ETUDIANT'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  Facture: {
    GET:     ['ADMIN', 'ETUDIANT'],
    POST:    ['ADMIN', 'ETUDIANT'],
    PUT:     ['ADMIN', 'ETUDIANT'],
    DELETE:  ['ADMIN', 'ETUDIANT'],
  },

  Departement: {
    GET:     ['ADMIN', 'FORMATEUR'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

  Categorie: {
    GET:     ['ADMIN', 'ETUDIANT', 'FORMATEUR'],
    POST:    ['ADMIN'],
    PUT:     ['ADMIN'],
    DELETE:  ['ADMIN'],
  },

};

// ─── Endpoints ManyToMany → ADMIN seulement
export const ASSIGN_PERMISSION = 'ADMIN';
