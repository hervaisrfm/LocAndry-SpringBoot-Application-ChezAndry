import api from './api';

export const getPaiements = async () => {
  const response = await api.get('/paiements');
  return response.data;
};

export const getPaiementById = async (id) => {
  const response = await api.get(`/paiements/${id}`);
  return response.data;
};

export const createPaiement = async (paiement) => {
  const response = await api.post('/paiements', paiement);
  return response.data;
};

export const updatePaiement = async (id, paiement) => {
  const response = await api.put(`/paiements/${id}`, paiement);
  return response.data;
};

export const deletePaiement = async (id) => {
  await api.delete(`/paiements/${id}`);
};

export const getPaiementsByContrat = async (contratId) => {
  const response = await api.get(`/paiements/contrat/${contratId}`);
  return response.data;
};

export const getImpayesDuMois = async () => {
  const response = await api.get('/paiements/impayes');
  return response.data;
};

export const getRetardsDuMois = async () => {
  const response = await api.get('/paiements/retards');
  return response.data;
};

export const getTotalLoyersEncaisses = async (mois, annee) => {
  const response = await api.get(`/paiements/total?mois=${mois}&annee=${annee}`);
  return response.data;
};

export const telechargerRecu = async (id) => {
  const response = await api.get(`/paiements/${id}/recu`, {
    responseType: 'blob'
  });
  return response.data;
};