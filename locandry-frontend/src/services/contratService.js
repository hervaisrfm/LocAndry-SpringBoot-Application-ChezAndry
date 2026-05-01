import api from './api';

export const getContrats = async () => {
  const response = await api.get('/contrats');
  return response.data;
};

export const getContratById = async (id) => {
  const response = await api.get(`/contrats/${id}`);
  return response.data;
};

export const createContrat = async (contrat) => {
  const response = await api.post('/contrats', contrat);
  return response.data;
};

export const updateContrat = async (id, contrat) => {
  const response = await api.put(`/contrats/${id}`, contrat);
  return response.data;
};

export const deleteContrat = async (id) => {
  await api.delete(`/contrats/${id}`);
};

export const getContratsByLocataire = async (locataireId) => {
  const response = await api.get(`/contrats/locataire/${locataireId}`);
  return response.data;
};

export const getContratsActifs = async () => {
  const response = await api.get('/contrats/actifs');
  return response.data;
};

export const terminerContrat = async (id) => {
  const response = await api.put(`/contrats/${id}/terminer`);
  return response.data;
};

export const resilierContrat = async (id) => {
  const response = await api.put(`/contrats/${id}/resilier`);
  return response.data;
};