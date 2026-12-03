import { useEffect, useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router';
import { authStore } from '@/lib/auth-store';

/** OIDC redirect target: exchanges the authorization code (PKCE) and returns to the console. */
export default function AuthCallback() {
	const navigate = useNavigate();
	const [failed, setFailed] = useState(false);
	const handled = useRef(false);

	useEffect(() => {
		if (handled.current) {
			return;
		}

		handled.current = true;
		authStore.completeLogin().then(
			returnTo => navigate(returnTo, { replace: true }),
			() => setFailed(true),
		);
	}, [navigate]);

	return (
		<main className="page-content account-page">
			{failed ? (
				<p className="error-message">Sign-in could not be completed. <Link to="/login">Try again</Link></p>
			) : (
				<div className="loading-state">Signing you in…</div>
			)}
		</main>
	);
}
