import type { Route } from './+types/home';
import { seo } from '@/lib/seo';
import { Dashboard } from '@/components/overview/dashboard';
import { demoDevices } from '@/data/demo-data';

export function meta({ matches, location }: Route.MetaArgs) {
	return seo({ matches, location }, {
		title: 'Fleet overview | Enterprise MDM',
		description: 'An Android-first enterprise mobile device management workspace for fleet visibility, policy governance, compliance and project delivery.',
        image: 'https://images.hostinger.com/0de73875-0622-42fd-b6f5-f44d0ee4b935/e561da30-102b-47d0-93fc-4f2ee15bcd21.png',
        jsonLd: [{ '@type': 'WebSite', name: 'Enterprise MDM' }, { '@type': 'Organization', name: 'Enterprise MDM' }],
	});
}

export function loader() { return { sample: demoDevices() }; }
export default function HomePage({loaderData}:Route.ComponentProps) {
	return <Dashboard sample={loaderData.sample} />;
}
