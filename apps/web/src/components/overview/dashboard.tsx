import { FleetSummary } from '@/components/overview/fleet-summary';
import { ComplianceChart } from '@/components/overview/compliance-chart';
import { AttentionPanel } from '@/components/overview/attention-panel';
import { RecentDevices } from '@/components/overview/recent-devices';
import { useWorkspace } from '@/hooks/use-workspace';
import type { Device } from '@/data/demo-data';
export function Dashboard({sample}:{sample:Device[]}){
 const ws=useWorkspace();const demo=!ws.auth.isAuthed;const devices=demo?sample:ws.devices.records;
 return <main className="page-content">{ws.error&&<p className="error-message">Workspace data could not be loaded. <button onClick={()=>{void ws.devices.reload();}}>Retry</button></p>}{ws.isLoading?<div className="loading-state">Loading your workspace…</div>:<><FleetSummary devices={devices} demo={demo}/><div className="overview-middle"><ComplianceChart devices={devices} demo={demo}/><AttentionPanel devices={devices}/></div><RecentDevices devices={devices}/></>}</main>;
}
