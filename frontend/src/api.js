// Small helpers shared by all pages.

// address of the Spring Boot API (set in .env as VITE_API_URL)
export const API = import.meta.env.VITE_API_URL;

// 74999 -> "Rs. 74,999"
export function money(amount) {
  return 'Rs. ' + Number(amount || 0).toLocaleString('en-IN');
}

// headers for a request that needs the logged-in user
export function authHeaders(token, json = false) {
  const headers = { Authorization: `Bearer ${token}` };
  if (json) headers['Content-Type'] = 'application/json';
  return headers;
}

// shown when fetch itself fails (no internet, or the free server is still waking up)
export const NO_SERVER = 'Could not reach the server. Check your internet, or wait a minute if the demo server is waking up, then try again.';
