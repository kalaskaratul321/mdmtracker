import { api, ApiRequestError, onUnauthorized, unwrap, type Schemas } from '@/api/client';
import { userManager } from '@/lib/oidc';

export type Me = Schemas['MeDto'];

export type AuthState =
	| { status: 'loading'; me: null }
	| { status: 'signedOut'; me: null }
	| { status: 'notProvisioned'; me: null }
	| { status: 'signedIn'; me: Me };

const LOADING: AuthState = { status: 'loading', me: null };
const SIGNED_OUT: AuthState = { status: 'signedOut', me: null };

let state: AuthState = LOADING;
let started = false;
const listeners = new Set<() => void>();

function set(next: AuthState) {
	state = next;
	listeners.forEach(listener => listener());
}

/** Loads the provisioned user, role and tenant for the current token from the API. */
async function loadMe() {
	try {
		set({ status: 'signedIn', me: await unwrap(api.GET('/api/v1/me')) });
	} catch (error) {
		if (error instanceof ApiRequestError && error.code === 'NOT_PROVISIONED') {
			set({ status: 'notProvisioned', me: null });
		} else {
			await userManager().removeUser();
			set(SIGNED_OUT);
		}
	}
}

/** One shared session for every component. */
function start() {
	if (started || typeof window === 'undefined') {
		return;
	}

	started = true;

	const manager = userManager();

	manager.events.addUserLoaded(() => void loadMe());
	manager.events.addUserUnloaded(() => set(SIGNED_OUT));
	manager.events.addUserSignedOut(() => void manager.removeUser());
	manager.events.addSilentRenewError(() => void manager.removeUser());
	onUnauthorized(() => {
		void manager.removeUser();
	});

	void manager.getUser().then(user => {
		if (user && !user.expired) {
			void loadMe();
		} else {
			set(SIGNED_OUT);
		}
	}, () => set(SIGNED_OUT));
}

export const authStore = {
	subscribe(listener: () => void) {
		start();
		listeners.add(listener);

		return () => listeners.delete(listener);
	},
	getSnapshot: () => state,
	getServerSnapshot: () => LOADING,

	/** Redirects to the IdP. Accounts are provisioned by an administrator; there is no signup. */
	login(returnTo = window.location.pathname + window.location.search) {
		return userManager().signinRedirect({ state: { returnTo } });
	},

	async logout() {
		try {
			await userManager().signoutRedirect();
		} catch {
			await userManager().removeUser();
		}
	},

	/** Finishes the redirect on the callback route and returns where the user was going. */
	async completeLogin(): Promise<string> {
		const user = await userManager().signinRedirectCallback();
		const returnTo = (user.state as { returnTo?: string } | undefined)?.returnTo;

		return returnTo && returnTo.startsWith('/') && !returnTo.startsWith('//') ? returnTo : '/';
	},
};
