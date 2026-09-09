const storageKey = 'gameserver.auth.v2';
let refreshPromise;

export function session() {
  try { return JSON.parse(sessionStorage.getItem(storageKey) || 'null'); }
  catch { return null; }
}

export function saveSession(data) {
  sessionStorage.setItem(storageKey, JSON.stringify({
    player: data.player, accessToken: data.accessToken, refreshToken: data.refreshToken,
    accessTokenExpireAt: data.accessTokenExpireAt, refreshTokenExpireAt: data.refreshTokenExpireAt,
  }));
}

export function clearSession() { sessionStorage.removeItem(storageKey); }

export class ApiError extends Error {
  constructor(message, status) { super(message); this.status = status; }
}

async function send(path, body, token, method = 'POST') {
  let response;
  try {
    response = await fetch('/api/players' + path, {
      method, signal: AbortSignal.timeout(12000), cache: 'no-store',
      headers: { ...(body === undefined ? {} : { 'Content-Type': 'application/json' }),
        ...(token ? { Authorization: 'Bearer ' + token } : {}) },
      ...(body === undefined ? {} : { body: JSON.stringify(body) }),
    });
  } catch { throw new ApiError('NETWORK', 0); }
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new ApiError(data.message || 'REQUEST_FAILED', response.status);
  return data;
}

async function refresh() {
  if (!refreshPromise) {
    const current = session();
    if (!current?.refreshToken) throw new ApiError('SESSION_EXPIRED', 401);
    refreshPromise = send('/refresh-token', { refreshToken: current.refreshToken })
      .then(data => { saveSession(data); return data; })
      .catch(error => {
        if (error.status === 400 || error.status === 401) clearSession();
        throw error;
      })
      .finally(() => { refreshPromise = undefined; });
  }
  return refreshPromise;
}

export async function api(path, body, authenticated = false, method = 'POST') {
  if (!authenticated) return send(path, body, null, method);
  let current = session();
  if (!current?.accessToken) throw new ApiError('SESSION_EXPIRED', 401);
  if (Date.parse(current.accessTokenExpireAt) < Date.now() + 10000) {
    await refresh();
    current = session();
  }
  try { return await send(path, body, current.accessToken, method); }
  catch (error) {
    if (error.status !== 401) throw error;
    await refresh();
    return send(path, body, session().accessToken, method);
  }
}

