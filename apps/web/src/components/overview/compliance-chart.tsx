import { useState } from 'react';
import { Link } from 'react-router';
import { ArrowUpRight } from 'lucide-react';
import { Area, AreaChart, CartesianGrid, XAxis, YAxis, ReferenceLine } from 'recharts';
import { ChartContainer, ChartTooltip, ChartTooltipContent } from '@/components/ui/chart';
import type { Device } from '@/data/demo-data';
export function ComplianceChart({devices,demo}:{devices:Device[];demo:boolean}) {
 const [range,setRange]=useState('7 days');
 const final=devices.length?Math.round(devices.filter(d=>d.status==='Compliant').length/devices.length*100):0;
 const count=range==='7 days'?7:14;
 const data=Array.from({length:count},(_,i)=>({day:i+1,value:Math.max(0,final-[8,7,5,6,3,2,0][Math.min(i,6)])}));
 return <section className="chart-section"><div className="section-heading"><div><span className="eyebrow">01 / SECURITY POSTURE</span><h2>Compliance over time</h2></div><select aria-label="Compliance chart range" value={range} onChange={e=>setRange(e.target.value)}><option>7 days</option><option>14 days</option></select></div><div className="chart-stat"><strong>{final}<span>%</span></strong><span>{demo?'Sample compliance trend':'Current fleet compliance'}<small>Target baseline: 95%</small></span></div>
 {demo?<ChartContainer config={{value:{label:'Compliance (%)',color:'hsl(var(--foreground))'}}} className="compliance-chart"><AreaChart data={data} margin={{top:15,right:15,left:-20,bottom:0}}><CartesianGrid vertical={false} strokeDasharray="3 4"/><XAxis dataKey="day" tickLine={false} axisLine={false} tickFormatter={n=>`Day ${n}`} tickMargin={12}/><YAxis domain={[60,100]} ticks={[60,70,80,90,100]} tickLine={false} axisLine={false} tickFormatter={n=>`${n}%`}/><ChartTooltip content={<ChartTooltipContent labelFormatter={(_value,payload)=>`Sample day ${payload?.[0]?.payload.day ?? '—'}`} />} /><ReferenceLine y={95} stroke="hsl(var(--primary))" strokeDasharray="4 4"/><Area type="monotone" dataKey="value" stroke="hsl(var(--foreground))" fill="hsl(var(--muted))" strokeWidth={2.5} isAnimationActive={false}/></AreaChart></ChartContainer>:<div className="empty-state">Historical evaluations will appear after a provider is connected.</div>}
 <div className="chart-legend"><span><i/>Compliant devices (%)</span><span><i className="target"/>95% target</span><Link to="/compliance">Explore findings <ArrowUpRight size={13}/></Link></div></section>;
}
