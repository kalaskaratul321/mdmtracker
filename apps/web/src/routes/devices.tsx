import type { Route } from './+types/devices';
import { seo } from '@/lib/seo';
import { demoDevices } from '@/data/demo-data';
import { DeviceInventory } from '@/components/devices/device-inventory';
export function meta({matches,location}:Route.MetaArgs){return seo({matches,location},{title:'Device inventory | Enterprise MDM',description:'Search and filter the Android device inventory, review ownership and compliance, and export a tenant-scoped fleet report.',image:'https://images.hostinger.com/0de73875-0622-42fd-b6f5-f44d0ee4b935/e561da30-102b-47d0-93fc-4f2ee15bcd21.png'});}
export function loader(){return {sample:demoDevices()};}
export default function Devices({loaderData}:Route.ComponentProps){return <DeviceInventory sample={loaderData.sample}/>;}
