import { useMemo, useSyncExternalStore } from 'react';
import { authStore } from '@/lib/auth-store';

/**
 * Session state for the signed-in user: user (role and tenant from `/api/v1/me`),
 * isAuthed, isLoading, notProvisioned, login, logout. No provider to mount.
 *
 * Tokens are in sessionStorage, which the server cannot read, so the session is
 * filled in after hydration. Render on `isLoading` instead of the signed-out state.
 */
export function useAuth() {
	const state = useSyncExternalStore(authStore.subscribe, authStore.getSnapshot, authStore.getServerSnapshot);

	return useMemo(
		() => ({
			user: state.me,
			isAuthed: state.status === 'signedIn',
			isLoading: state.status === 'loading',
			notProvisioned: state.status === 'notProvisioned',
			login: authStore.login,
			logout: authStore.logout,
		}),
		[state],
	);
}

export default useAuth;
