import type { Route } from './+types/login';
import { seo } from '@/lib/seo';
import { LoginForm } from '@/components/account/login-form';
export function meta({matches,location}:Route.MetaArgs){return seo({matches,location},{title:'Sign in | Enterprise MDM',description:'Sign in to your private enterprise mobile device management workspace or reset your account password.',noindex:true,image:'https://images.hostinger.com/0de73875-0622-42fd-b6f5-f44d0ee4b935/e561da30-102b-47d0-93fc-4f2ee15bcd21.png'});}
export default function Login(){return <LoginForm/>;}
