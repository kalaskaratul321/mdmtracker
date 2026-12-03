import { useState } from 'react';
import { Link } from 'react-router';
import { Shield, Terminal, ArrowUpRight, Plus, Check, AlertTriangle } from 'lucide-react';
import { useWorkspace } from '@/hooks/use-workspace';
import { useDisclosure } from '@/hooks/use-disclosure';
import { useFormSubmission } from '@/hooks/use-form-submission';
import { demoCommands, type Command } from '@/data/demo-data';
import { Dialog, DialogContent, DialogTitle, DialogDescription } from '@/components/ui/dialog';
import { Table, TableHeader, TableHead, TableRow, TableBody, TableCell } from '@/components/ui/table';

// Capability-aware action catalogue. No full device wipe is offered from this
// console: BYOD offboarding defaults to work-profile retire, and corporate
// wipe is a future high-risk action that requires the provider integration.
const ACTIONS = [
	{ value: 'Lock' as const, risk: 'high' as const, note: 'Lock the device screen and require the work-profile password.' },
	{ value: 'Reboot' as const, risk: 'low' as const, note: 'Restart the device. Queued for dispatch when a provider is connected.' },
	{ value: 'Retire work profile' as const, risk: 'high' as const, note: 'Remove the managed work profile. BYOD offboarding default; personal data is excluded.' },
];

export function CommandPanel() {
	const ws = useWorkspace();
	const commands = ws.auth.isAuthed ? ws.commands.records : demoCommands;
	const [selected, setSelected] = useState<Command | null>(null);
	const editor = useDisclosure();
	// One key per opened request form, so a retried submit is recorded once.
	const [idempotencyKey, setIdempotencyKey] = useState('');
	const [error, setError] = useState('');
	const [busy, setBusy] = useState('');
	const devices = ws.auth.isAuthed ? ws.devices.records : [];

	const form = useFormSubmission({
		submit: async (values) => {
			const device = devices.find((d) => d.id === values.device);
			if (!device) throw new Error('Select a device');
			const def = ACTIONS.find((a) => a.value === values.action) ?? ACTIONS[0];
			// The server decides the initial state: high-risk actions start as "Awaiting approval".
			await ws.commands.request({ deviceId: device.id, action: def.value, reason: String(values.reason || '') }, idempotencyKey);
			editor.close();
			void ws.audit.reload();
		},
	});

	async function approve(c: Command) {
		setBusy(c.id);
		setError('');
		try {
			await ws.commands.approve(c.id);
			void ws.audit.reload();
		} catch {
			setError('The command could not be approved. Check your permissions and try again.');
		} finally {
			setBusy('');
		}
	}

	return (
		<section>
			<div className="section-heading">
				<div>
					<span className="eyebrow">AUTHORIZED / ASYNCHRONOUS / AUDITABLE</span>
					<h2>Command history</h2>
				</div>
				{ws.canEdit ? (
					<button className="primary-button" onClick={() => { setIdempotencyKey(crypto.randomUUID()); editor.open(); }} disabled={!devices.length}>
						<Plus size={17} /> Request command
					</button>
				) : (
					<Link className="secondary-button" to="/login">Sign in to request commands <ArrowUpRight size={16} /></Link>
				)}
			</div>

			<div className="info-message">
				<Shield size={18} />
				{ws.auth.isAuthed
					? 'Commands are recorded with a reason and audited. High-risk actions require approval before dispatch. No action is sent to a device until Android Enterprise is connected.'
					: 'Live commands are unavailable. No action is sent to a device from this console until a provider is connected.'}
			</div>

			{error && <p className="error-message">{error}</p>}

			{ws.isLoading ? (
				<div className="loading-state">Loading commands…</div>
			) : ws.error ? (
				<p className="error-message">Unable to load commands. <button onClick={() => void ws.commands.reload()}>Retry</button></p>
			) : (
				<Table>
					<TableHeader>
						<TableRow>
							<TableHead>Action</TableHead>
							<TableHead>Target device</TableHead>
							<TableHead>Reason</TableHead>
							<TableHead>State</TableHead>
							<TableHead />
						</TableRow>
					</TableHeader>
					<TableBody>
						{commands.map((c) => (
							<TableRow key={c.id}>
								<TableCell><strong>{c.action}</strong></TableCell>
								<TableCell>{c.deviceName}</TableCell>
								<TableCell>{c.reason}</TableCell>
								<TableCell><span className={`status-badge ${c.state === 'Awaiting approval' ? 'danger' : ''}`}><i />{c.state}</span></TableCell>
								<TableCell>
									<div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
										{ws.canEdit && c.state === 'Awaiting approval' && (
											<button className="secondary-button" disabled={busy === c.id} onClick={() => void approve(c)}>
												<Check size={15} />{busy === c.id ? 'Approving…' : 'Approve'}
											</button>
										)}
										<button aria-label={`Inspect ${c.action} command`} onClick={() => setSelected(c)}><ArrowUpRight size={17} /></button>
									</div>
								</TableCell>
							</TableRow>
						))}
					</TableBody>
				</Table>
			)}

			{!commands.length && !ws.isLoading && (
				<div className="empty-state">
					<Terminal size={26} />
					<p>No command requests in this workspace. {ws.canEdit && !devices.length ? 'Enroll a device before requesting a command.' : ''}</p>
				</div>
			)}

			<div className="command-safety">
				<h2>An accepted command is not a completed command.</h2>
				<p>Requested → approval → queued → dispatched → provider accepted → device acknowledged → succeeded. Failed, expired and unknown outcomes must remain explicit.</p>
				<div className="detail-grid">
					<div><small>Corporate wipe</small><strong>High-risk authorization + approval</strong></div>
					<div><small>BYOD offboarding</small><strong>Work-profile retire only by default</strong></div>
				</div>
			</div>

			<Dialog open={editor.isOpen} onOpenChange={(open) => (open ? editor.open() : editor.close())}>
				<DialogContent className="mdm-dialog">
					<DialogTitle>Request a command</DialogTitle>
					<DialogDescription>Android Enterprise · capability-checked · audited. Dispatch requires the provider integration.</DialogDescription>
					{!devices.length ? (
						<div className="empty-state">No enrolled devices are available in your tenant. Enroll a device first.</div>
					) : (
						<form key={form.status} onSubmit={form.onSubmit} className="editor-form">
							<input {...form.honeypotProps} />
							<label>Target device
								<select name="device" required defaultValue="">
									<option value="" disabled>Select a device…</option>
									{devices.map((d) => <option key={d.id} value={d.id}>{d.name} · {d.model} · {d.ownership}</option>)}
								</select>
							</label>
							<label>Action
								<select name="action" required defaultValue="Lock">
									{ACTIONS.map((a) => <option key={a.value} value={a.value}>{a.value}{a.risk === 'high' ? ' · requires approval' : ''}</option>)}
								</select>
							</label>
							<label>Reason<textarea name="reason" rows={3} maxLength={1500} required placeholder="Why is this command being requested? e.g. Reported lost by device owner; identity verified." /></label>
							<div className="info-message"><AlertTriangle size={16} />BYOD devices: only the managed work profile is affected. Personal data is never wiped from this console.</div>
							{form.isError && <p className="error-message">The command could not be recorded. Verify the fields and your permissions.</p>}
							<button className="primary-button" disabled={form.isSubmitting}>{form.isSubmitting ? 'Recording…' : 'Record command request'}</button>
						</form>
					)}
				</DialogContent>
			</Dialog>

			<Dialog open={Boolean(selected)} onOpenChange={(open) => { if (!open) setSelected(null); }}>
				<DialogContent className="mdm-dialog">
					<DialogTitle>{selected?.action} · {selected?.deviceName}</DialogTitle>
					<DialogDescription>Read-only {ws.auth.isAuthed ? 'command record' : 'sample command timeline'}</DialogDescription>
					<p>{selected?.reason}</p>
					<p className="status-badge">{selected?.state}</p>
					<ol className="command-timeline">
						<li>Request recorded with reason</li>
						<li>Ownership and permission evaluated</li>
						<li>{selected?.state === 'Awaiting approval' ? 'Awaiting an independent approver' : 'Approval completed'}</li>
						<li>{selected?.state === 'Succeeded' ? 'Device completion acknowledged' : selected?.state === 'Provider accepted' ? 'Provider accepted; completion not confirmed' : 'Not dispatched — provider not connected'}</li>
					</ol>
					<p className="muted">This view does not issue, approve or simulate a real remote action. Dispatch to the device requires the Android Enterprise integration.</p>
				</DialogContent>
			</Dialog>
		</section>
	);
}
