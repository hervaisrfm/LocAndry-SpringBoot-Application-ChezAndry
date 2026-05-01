import api from './api';

// Récupérer l'évolution des loyers sur les 6 derniers mois
export const getEvolutionLoyers = async () => {
  const response = await api.get('/statistiques/evolution-loyers');
  return response.data;
};

// Récupérer l'évolution du taux d'occupation
export const getEvolutionOccupation = async () => {
  const response = await api.get('/statistiques/evolution-occupation');
  return response.data;
};

// Récupérer la répartition des paiements
export const getRepartitionPaiements = async () => {
  const response = await api.get('/statistiques/repartition-paiements');
  return response.data;
};

// Récupérer les impayés par mois
export const getImpayesParMois = async () => {
  const response = await api.get('/statistiques/impayes-par-mois');
  return response.data;
};