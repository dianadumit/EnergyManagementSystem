import { getToken } from '../utils/auth';

const BASE = 'http://localhost';

async function request(path, { method = 'GET', body, headers } = {}) {

  const token = getToken();

  const authHeader = token
      ? { Authorization: `Bearer ${token}` }
      : {};

  const opts = {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...authHeader,
      ...(headers || {}),
    },
    credentials: 'include',
  };
  console.log("Sending to backend:", `${BASE}${path}`, "headers:", opts.headers);


  if (body !== undefined) {
    opts.body = JSON.stringify(body);
  }

  const res = await fetch(`${BASE}${path}`, opts);

  if (!res.ok) {
    const text = await res.text().catch(() => '');
    const msg = text || res.statusText || `HTTP ${res.status}`;
    throw new Error(msg);
  }

  if (res.status === 204) return;

  const raw = await res.text();
  if (!raw) return;

  try {
    return JSON.parse(raw);
  } catch {
    return raw;
  }
}

export const http = {
  get: (url) => request(url),
  post: (url, body) => request(url, { method: 'POST', body }),
  put: (url, body) => request(url, { method: 'PUT', body }),
  del: (url, body) => request(url, { method: 'DELETE', body }),
};
