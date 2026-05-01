import api from './api';

export const getLocataires = async () => {
  const response = await api.get('/locataires');
  return response.data;
};

export const getLocataireById = async (id) => {
  const response = await api.get(`/locataires/${id}`);
  return response.data;
};

export const createLocataire = async (locataire) => {
  const response = await api.post('/locataires', locataire);
  return response.data;
};

export const updateLocataire = async (id, locataire) => {
  const response = await api.put(`/locataires/${id}`, locataire);
  return response.data;
};

export const deleteLocataire = async (id) => {
  await api.delete(`/locataires/${id}`);
};

export const searchLocataires = async (keyword) => {
  const response = await api.get(`/locataires/search?keyword=${keyword}`);
  return response.data;
};