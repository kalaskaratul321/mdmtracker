import { useState } from 'react';
import { Link } from 'react-router';
import { LockKeyhole, ArrowRight, Shield } from 'lucide-react';
import { useAuth } from '@/hooks/use-auth';

/**
 * Sign-in goes through the organization's identity provider (OIDC authorization code
 * + PKCE). Passwords, MFA and password reset are handled by the IdP, not this console.
 */
export function LoginForm(){
 const auth=useAuth();const [busy,setBusy]=useState(false);const [failed,setFailed]=useState(false);
 const signIn=async()=>{setBusy(true);setFailed(false);try{await auth.login('/');}catch{setFailed(true);setBusy(false);}};
 return <main className="page-content account-page"><span className="eyebrow">YOUR SECURE WORKSPACE</span><h1>Welcome back<span className="red-period">.</span></h1><p>Sign in to your organization’s management console.</p><div className="login-panel"><LockKeyhole size={26}/>{auth.isAuthed?<p className="info-message">You are signed in as {auth.user?.email}. <Link to="/">Go to the console</Link></p>:<><button className="primary-button" disabled={busy||auth.isLoading} onClick={()=>void signIn()}>{busy?'Redirecting…':'Sign in with your organization'}<ArrowRight size={17}/></button><p className="muted">You will be redirected to your identity provider. Use it to reset a forgotten password.</p></>}{failed&&<p className="error-message">The identity provider could not be reached. Try again later.</p>}{auth.notProvisioned&&<p className="error-message">Your account has not been added to an organization. Ask your administrator for access. <button className="text-link" onClick={()=>void auth.logout()}>Sign out</button></p>}</div><div className="account-note"><Shield size={20}/><p>Access is by administrator invitation. Accounts are assigned to one organization with a named role. <Link to="/">Explore the read-only demo</Link></p></div></main>;
}
