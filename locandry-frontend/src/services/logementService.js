import api from './api';

export const getLogements = async () => {
  const response = await api.get('/logements');
  return response.data;
};

export const getLogementById = async (id) => {
  const response = await api.get(`/logements/${id}`);
  return response.data;
};

export const createLogement = async (logement) => {
  const response = await api.post('/logements', logement);
  return response.data;
};

export const updateLogement = async (id, logement) => {
  const response = await api.put(`/logements/${id}`, logement);
  return response.data;
};

export const deleteLogement = async (id) => {
  await api.delete(`/logements/${id}`);
};

export const getLogementsByStatut = async (statut) => {
  const response = await api.get(`/logements/statut/${statut}`);
  return response.data;
};

export const getLogementsByType = async (type) => {
  const response = await api.get(`/logements/type/${type}`);
  return response.data;
};

export const getLogementsDisponibles = async () => {
  const response = await api.get('/logements/disponibles');
  return response.data;
};