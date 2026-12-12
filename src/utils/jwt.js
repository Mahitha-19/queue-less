export function decodeJwt(token) {
  try {
    const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(payload));
  } catch {
    return null;
  }
}

export function isExpired(token) {
  const p = decodeJwt(token);
  return !p || !p.exp || p.exp * 1000 < Date.now();
}