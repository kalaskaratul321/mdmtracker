import createClient, { type Middleware } from 'openapi-fetch';
import { getAccessToken } from '@/lib/oidc';
import type { components, paths } from './schema';

/**
 * Typed client for the Spring Boot API, generated from its OpenAPI contract
 * (`src/api/openapi.json` → `schema.d.ts`, regenerate with `npm run api:generate`).
 */
export const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '');

export type Schemas = components['schemas'];

type UnauthorizedListener = () => void;
const unauthorizedListeners = new Set<UnauthorizedListener>();

/** Called when the API rejects the access token, so the session can be cleared. */
export function onUnauthorized(listener: UnauthorizedListener) {
	unauthorizedListeners.add(listener);

	return () => unauthorizedListeners.delete(listener);
}

const bearer: Middleware = {
	async onRequest({ request }) {
		const token = await getAccessToken();

		if (token) {
			request.headers.set('Authorization', `Bearer ${token}`);
		}

		return request;
	},
	onResponse({ request, response }) {
		if (response.status === 401 && request.headers.has('Authorization')) {
			unauthorizedListeners.forEach(listener => listener());
		}

		return response;
	},
};

export const api = createClient<paths>({ baseUrl: API_BASE_URL });

api.use(bearer);

/** The API's error envelope as a thrown error. */
export class ApiRequestError extends Error {
	constructor(
		readonly status: number,
		readonly code: string,
		message: string,
		readonly fieldErrors: Record<string, string> = {},
		readonly correlationId?: string,
	) {
		super(message);
		this.name = 'ApiRequestError';
	}
}

type ApiResult<T> = { data?: T; error?: unknown; response: Response };

/** Returns the body of a successful call, or throws {@link ApiRequestError}. */
export async function unwrap<T>(call: Promise<ApiResult<T>>): Promise<T> {
	const { data, error, response } = await call;

	if (!response.ok) {
		const body = (error ?? {}) as Partial<{ code: string; message: string; fieldErrors: Record<string, string>; correlationId: string }>;

		throw new ApiRequestError(
			response.status,
			body.code ?? `HTTP_${response.status}`,
			body.message ?? response.statusText,
			body.fieldErrors,
			body.correlationId ?? response.headers.get('X-Correlation-Id') ?? undefined,
		);
	}

	return data as T;
}

/** Downloads a file endpoint (e.g. the audited CSV export) with the bearer token. */
export async function downloadFile(path: string, filename: string) {
	const token = await getAccessToken();
	const response = await fetch(API_BASE_URL + path, { headers: token ? { Authorization: `Bearer ${token}` } : {} });

	if (!response.ok) {
		throw new ApiRequestError(response.status, `HTTP_${response.status}`, response.statusText);
	}

	const url = URL.createObjectURL(await response.blob());
	const link = document.createElement('a');

	link.href = url;
	link.download = filename;
	link.click();
	URL.revokeObjectURL(url);
}
