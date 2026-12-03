import { api, unwrap } from '@/api/client';
import { useAuth } from '@/hooks/use-auth';
import { useApiList } from '@/hooks/use-api-list';
import type { Audit, Command, Device, Policy, Tracker } from '@/data/demo-data';
import type { Schemas } from '@/api/client';

const AUDIT_PAGE = 200;
const READ_ROLES = ['owner', 'admin', 'security', 'helpdesk', 'auditor'];

/** Everything the console reads for the signed-in tenant, plus the domain actions. */
export function useWorkspace() {
	const auth = useAuth();
	const enabled = auth.isAuthed && READ_ROLES.includes(auth.user?.role ?? '');

	const devices = useApiList<Device>('devices', () => unwrap(api.GET('/api/v1/devices')), enabled);
	const policies = useApiList<Policy>('policies', () => unwrap(api.GET('/api/v1/policies')), enabled);
	const tracker = useApiList<Tracker>('tracker', () => unwrap(api.GET('/api/v1/tracker')), enabled);
	const audit = useApiList<Audit>(
		'audit',
		async () => (await unwrap(api.GET('/api/v1/audit', { params: { query: { limit: AUDIT_PAGE } } }))).items,
		enabled,
	);
	const commands = useApiList<Command>('commands', () => unwrap(api.GET('/api/v1/commands')), enabled);
	const lists = [devices, policies, tracker, audit, commands];

	return {
		auth,
		devices: {
			...devices,
			register: async (body: Schemas['DeviceDetails']) => {
				const device = await unwrap(api.POST('/api/v1/devices', { body }));
				await devices.reload();
				return device;
			},
		},
		policies: {
			...policies,
			createDraft: async (details: Schemas['PolicyDetails'], sourcePolicyId?: string) => {
				const policy = await unwrap(api.POST('/api/v1/policies', { body: { details, sourcePolicyId } }));
				await policies.reload();
				return policy;
			},
			publish: async (id: string) => {
				const policy = await unwrap(api.POST('/api/v1/policies/{id}/publish', { params: { path: { id } } }));
				await policies.reload();
				return policy;
			},
		},
		tracker,
		audit,
		commands: {
			...commands,
			/** Pass the same idempotency key when retrying one submission, so it is recorded once. */
			request: async (body: Schemas['RequestCommandRequest'], idempotencyKey: string) => {
				const command = await unwrap(api.POST('/api/v1/commands', {
					body,
					headers: { 'Idempotency-Key': idempotencyKey },
				}));
				await commands.reload();
				return command;
			},
			approve: async (id: string) => {
				const command = await unwrap(api.POST('/api/v1/commands/{id}/approve', { params: { path: { id } } }));
				await commands.reload();
				return command;
			},
		},
		isLoading: auth.isLoading || (enabled && lists.some(list => list.isLoading)),
		error: lists.some(list => list.error),
		canEdit: auth.user?.role === 'owner' || auth.user?.role === 'admin',
	};
}
