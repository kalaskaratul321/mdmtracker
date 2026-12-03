import { useCallback, useEffect, useRef, useState } from 'react';

/**
 * One list from the API with loading and error state. `key` identifies the query;
 * the loader is read from a ref so callers can pass an inline function.
 */
export function useApiList<T>(key: string, loader: () => Promise<T[]>, enabled: boolean) {
	const [records, setRecords] = useState<T[]>([]);
	const [isLoading, setIsLoading] = useState(enabled);
	const [error, setError] = useState<unknown>(null);
	const request = useRef(0);
	const loaderRef = useRef(loader);

	loaderRef.current = loader;

	const reload = useCallback(async () => {
		const current = ++request.current;

		if (!enabled) {
			setRecords([]);
			setIsLoading(false);

			return;
		}

		setIsLoading(true);
		setError(null);

		try {
			const items = await loaderRef.current();

			if (current === request.current) {
				setRecords(items);
			}
		} catch (loadError) {
			if (current === request.current) {
				setError(loadError);
			}
		} finally {
			if (current === request.current) {
				setIsLoading(false);
			}
		}
	}, [key, enabled]);

	useEffect(() => {
		void reload();
	}, [reload]);

	return { records, isLoading, error, reload };
}
