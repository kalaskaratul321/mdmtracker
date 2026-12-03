/// <reference types="vite/client" />

type HorizonsBannerAttrs = {
	src: string;
	'template-redirect-url': string;
	'template-main-text'?: string;
	'template-cta-text'?: string;
	'template-theme'?: string;
};

declare module 'virtual:horizons-banner' {
	export const bannerAttrs: HorizonsBannerAttrs | null;
	export const isDev: boolean;
}

declare module 'virtual:horizons-runtime';
declare module 'virtual:horizons-edit-mode';
declare module 'virtual:horizons-iframe-route-restoration';
declare module 'virtual:session-journal-client';

interface ImportMetaEnv {
	/** Spring Boot API origin, e.g. https://api.example.com (default http://localhost:8080). */
	readonly VITE_API_BASE_URL?: string;
	/** OIDC issuer, e.g. a Keycloak realm URL. */
	readonly VITE_OIDC_AUTHORITY?: string;
	/** Public OIDC client id registered for the console (authorization code + PKCE). */
	readonly VITE_OIDC_CLIENT_ID?: string;
	readonly VITE_OIDC_SCOPE?: string;
}
