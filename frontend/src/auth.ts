import Keycloak from 'keycloak-js';

export const keycloak = import.meta.env.VITE_AUTH_ENABLED === 'true'
  ? new Keycloak({
    url: import.meta.env.VITE_OIDC_URL || 'http://localhost:8090',
    realm: 'banking',
    clientId: 'banking-web',
  })
  : null;

export function initializeAuth(): Promise<boolean> {
  return keycloak?.init({ flow: 'standard', pkceMethod: 'S256', checkLoginIframe: false }) ?? Promise.resolve(true);
}

export async function accessToken(): Promise<string | undefined> {
  if (!keycloak) return undefined;
  await keycloak.updateToken(30);
  return keycloak.token;
}
