const ACCESS = 'plms_access';
const REFRESH = 'plms_refresh';
const USER = 'plms_user';

export const tokenStore = {
  get access() { return localStorage.getItem(ACCESS); },
  get refresh() { return localStorage.getItem(REFRESH); },
  get user() {
    const raw = localStorage.getItem(USER);
    return raw ? JSON.parse(raw) : null;
  },
  set(session) {
    localStorage.setItem(ACCESS, session.accessToken);
    localStorage.setItem(REFRESH, session.refreshToken);
    localStorage.setItem(USER, JSON.stringify({
      userId: session.userId, email: session.email, roles: session.roles || [],
    }));
  },
  updateAccess(accessToken, refreshToken) {
    localStorage.setItem(ACCESS, accessToken);
    if (refreshToken) localStorage.setItem(REFRESH, refreshToken);
  },
  clear() {
    localStorage.removeItem(ACCESS);
    localStorage.removeItem(REFRESH);
    localStorage.removeItem(USER);
  },
};
