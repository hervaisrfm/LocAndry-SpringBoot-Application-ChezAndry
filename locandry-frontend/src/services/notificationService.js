import api from './api';

export const getNotifications = async () => {
  const response = await api.get('/notifications');
  return response.data;
};

export const marquerCommeLue = async (id) => {
  const response = await api.put(`/notifications/${id}/lu`);
  return response.data;
};

export const marquerToutesCommeLues = async () => {
  const response = await api.put('/notifications/marquer-toutes-lues');
  return response.data;
};