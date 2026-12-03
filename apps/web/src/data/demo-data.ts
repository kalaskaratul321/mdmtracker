import type { Schemas } from '@/api/client';
export type Device = Schemas['DeviceDto'];
export type Policy = Schemas['PolicyDto'];
export type Tracker = Schemas['TrackerItemDto'];
export type Audit = Schemas['AuditEventDto'];
export type Command = Schemas['CommandDto'];
const people = ['Olivia Bennett','James Wilson','Amelia Clarke','Noah Williams','Isla Robinson','Oliver Davies','Mia Thompson','Henry Evans'];
export function demoDevices(): Device[] {
 const now = Date.now();
 return Array.from({length:24},(_,i) => ({id:`demo-${i+1}`,platform:'Android',created:new Date(now - (24+i)*86400000).toISOString(),updated:new Date(now-300000).toISOString(),name:`AND-${String(i+101).padStart(4,'0')}`,model:['Samsung Galaxy S24','Google Pixel 9','Samsung Galaxy A55','Samsung Galaxy Tab S9'][i%4],os:i===3?'12':i%3===0?'14':'15',ownership:i%4===2?'BYOD':'Corporate',assignedUser:people[i%people.length],groupName:['Head office','Field operations','Engineering'][i%3],status:i===3||i===8?'Non-compliant':i===12?'Offline':i===20?'Unknown':'Compliant',lastSeen:new Date(now-(i===12?3*86400000:((i%8)+1)*60000)).toISOString(),policyName:i%4===2?'BYOD work profile':'Corporate baseline'}));
}
export const demoPolicies = [
 {id:'policy-demo-1',name:'Corporate baseline',description:'Password protection, minimum OS version and standard work apps for corporate-owned Android devices.',platform:'Android Enterprise',ownership:'Corporate',status:'Published',version:3,minOs:14,requirePassword:true,disableCamera:false},
 {id:'policy-demo-2',name:'BYOD work profile',description:'Protect work data while preserving personal profile privacy. No personal-device full wipe.',platform:'Android Enterprise',ownership:'BYOD',status:'Published',version:2,minOs:13,requirePassword:true,disableCamera:false},
 {id:'policy-demo-3',name:'Dedicated device',description:'Draft for corporate kiosk devices. Requires platform validation before rollout.',platform:'Android Enterprise',ownership:'Corporate',status:'Draft',version:1,minOs:14,requirePassword:true,disableCamera:true},
] as Policy[];
export const demoAudit = [
 {id:'a1',actor:'IT Administrator',action:'Policy version published',target:'Corporate baseline · v3',outcome:'Success',correlation:'DEMO-001'},
 {id:'a2',actor:'Compliance engine',action:'Non-compliance detected',target:'AND-0104 · minimum OS',outcome:'Finding',correlation:'DEMO-002'},
 {id:'a3',actor:'IT Administrator',action:'Enrollment completed',target:'AND-0124 · Corporate',outcome:'Success',correlation:'DEMO-003'},
 {id:'a4',actor:'Security Analyst',action:'Compliance evidence reviewed',target:'AND-0109',outcome:'Success',correlation:'DEMO-004'},
] as Audit[];
export const demoCommands = [
 {id:'cmd1',action:'Lock',deviceName:'AND-0104',reason:'Reported lost by device owner; identity verified.',state:'Provider accepted'},
 {id:'cmd2',action:'Reboot',deviceName:'AND-0107',reason:'Approved support troubleshooting.',state:'Succeeded'},
 {id:'cmd3',action:'Retire work profile',deviceName:'AND-0111',reason:'Employee offboarding; personal data excluded.',state:'Awaiting approval'},
] as Command[];
