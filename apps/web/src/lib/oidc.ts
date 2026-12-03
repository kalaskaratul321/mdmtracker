import { UserManager, WebStorageStateStore } from 'oidc-client-ts';

/**
 * OIDC authorization code + PKCE against the tenant IdP (Keycloak in local dev).
 * Tokens live in sessionStorage, so the server never sees them and server-rendered
 * pages stay identical for every visitor (they are edge-cached by URL).
 */
export const OIDC_CALLBACK_PATH = '/auth/callback';

const env = import.meta.env;

let manager: UserManager | null = null;

export function userManager(): UserManager {
	if (typeof window === 'undefined') {
		throw new Error('OIDC runs in the browser only');
	}

	manager ??= new UserManager({
		authority: env.VITE_OIDC_AUTHORITY || 'http://localhost:8081/realms/mdm',
		client_id: env.VITE_OIDC_CLIENT_ID || 'mdm-console',
		redirect_uri: window.location.origin + OIDC_CALLBACK_PATH,
		post_logout_redirect_uri: window.location.origin + '/',
		response_type: 'code',
		scope: env.VITE_OIDC_SCOPE || 'openid profile email',
		automaticSilentRenew: true,
		userStore: new WebStorageStateStore({ store: window.sessionStorage }),
	});

	return manager;
}

/** A current access token, or null when signed out or expired. */
export async function getAccessToken(): Promise<string | null> {
	if (typeof window === 'undefined') {
		return null;
	}

	const user = await userManager().getUser();

	return user && !user.expired ? user.access_token : null;
}
