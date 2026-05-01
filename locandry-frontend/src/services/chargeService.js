import api from './api';

// Factures JIRAMA
export const getFactures = async () => {
  const response = await api.get('/factures-jirama');
  return response.data;
};

export const getFactureById = async (id) => {
  const response = await api.get(`/factures-jirama/${id}`);
  return response.data;
};

export const getFactureByMoisAnnee = async (mois, annee) => {
  const response = await api.get(`/factures-jirama/mois-annee?mois=${mois}&annee=${annee}`);
  return response.data;
};

export const createFacture = async (facture) => {
  const response = await api.post('/factures-jirama', facture);
  return response.data;
};

export const updateFacture = async (id, facture) => {
  const response = await api.put(`/factures-jirama/${id}`, facture);
  return response.data;
};

export const deleteFacture = async (id) => {
  await api.delete(`/factures-jirama/${id}`);
};

// Charges locataires
export const getCharges = async () => {
  const response = await api.get('/charges');
  return response.data;
};

export const getChargesByMoisAnnee = async (mois, annee) => {
  const response = await api.get(`/charges/mois-annee?mois=${mois}&annee=${annee}`);
  return response.data;
};

export const getChargesByContrat = async (contratId) => {
  const response = await api.get(`/charges/contrat/${contratId}`);
  return response.data;
};

export const genererCharges = async (mois, annee) => {
  const response = await api.post(`/charges/generer?mois=${mois}&annee=${annee}`);
  return response.data;
};

export const supprimerChargesDuMois = async (mois, annee) => {
  await api.delete(`/charges/mois-annee?mois=${mois}&annee=${annee}`);
};

export const getTotalCharges = async (mois, annee) => {
  const response = await api.get(`/charges/total?mois=${mois}&annee=${annee}`);
  return response.data;
};

export const chargesExistent = async (mois, annee) => {
  const response = await api.get(`/charges/exists?mois=${mois}&annee=${annee}`);
  return response.data;
};