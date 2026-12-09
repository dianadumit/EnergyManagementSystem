const TOKEN_KEY = 'jwt';
const ROLE_KEY = 'role';
const USER_ID_KEY = 'userId';


export function saveLoginData(token, role, userId) {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(ROLE_KEY, role);
  localStorage.setItem(USER_ID_KEY, userId);
}

export function saveToken(token) { localStorage.setItem(TOKEN_KEY, token); }
export function getToken() { return localStorage.getItem(TOKEN_KEY); }
export function clearToken() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(ROLE_KEY);
  localStorage.removeItem(USER_ID_KEY);
}
export function isLoggedIn() { return !!getToken(); }
export function getRole() {
  return localStorage.getItem(ROLE_KEY);
}

export function getUserId() {
  return localStorage.getItem(USER_ID_KEY);
}
