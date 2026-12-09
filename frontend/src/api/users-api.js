import { http } from './rest-client';

export const UsersAPI = {
  list: () => http.get('/api/users'),
  get: (id) => http.get(`/api/users/${id}`),
  create: (payload) => http.post('/api/users', payload),
  update: (id, payload) => http.put(`/api/users/${id}`, payload),
  changePassword: (id, payload) => http.put(`/api/users/${id}/password`, payload),
  remove: (id) => http.del(`/api/users/${id}`)
};
