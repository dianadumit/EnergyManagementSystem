import { http } from './rest-client';

export const DevicesAPI = {
  list: () => http.get('/api/devices'),
  get: (id) => http.get(`/api/devices/${id}`),
  create: (payload) => http.post('/api/devices', payload),
  update: (id, payload) => http.put(`/api/devices/${id}`, payload),
  remove: (id) => http.del(`/api/devices/${id}`)
};
