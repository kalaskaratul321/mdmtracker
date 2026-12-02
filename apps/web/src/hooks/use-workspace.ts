import { useAuth } from '@/hooks/use-auth';
import { usePocketbaseRecords } from '@/hooks/use-pocketbase-records';
import type { Device, Policy, Tracker, Audit, Command } from '@/data/demo-data';
export function useWorkspace() {
 const auth = useAuth();
 const enabled = !auth.isLoading && auth.isAuthed;
 const devices = usePocketbaseRecords<Device>('mdm_devices',{enabled});
 const policies = usePocketbaseRecords<Policy>('mdm_policies',{enabled,sort:'-created'});
 const tracker = usePocketbaseRecords<Tracker>('mdm_tracker',{enabled});
 const audit = usePocketbaseRecords<Audit>('mdm_audit',{enabled,sort:'-created'});
 const commands = usePocketbaseRecords<Command>('mdm_commands',{enabled,sort:'-created'});
 return {auth,devices,policies,tracker,audit,commands,isLoading:auth.isLoading || (enabled && [devices,policies,tracker,audit,commands].some(x=>x.isLoading)),error:[devices,policies,tracker,audit,commands].some(x=>x.error),canEdit:auth.user?.role==='owner'||auth.user?.role==='admin'};
}
