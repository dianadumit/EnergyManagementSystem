import { http } from './rest-client';

export const AuthAPI = {
  login: (username, password) =>
      http.post('/api/auth/login', { username, password }),

  register: (username, password, email, role) =>
      http.post('/api/auth/register', { username, password, email, role })
};
