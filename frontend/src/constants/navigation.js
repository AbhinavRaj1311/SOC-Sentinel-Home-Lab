import {
  LayoutDashboard,
  ShieldAlert,
  SearchCode,
  Flame,
  Server,
  FileCode2,
  FileText,
  ScrollText,
  Users,
  Settings,
} from 'lucide-react';
import { ROLES } from './roles';

export const NAV_ITEMS = [
  { label: 'Dashboard', path: '/', icon: LayoutDashboard, roles: null },
  { label: 'Security Alerts', path: '/alerts', icon: ShieldAlert, roles: null },
  { label: 'Investigation Center', path: '/investigations', icon: SearchCode, roles: null },
  { label: 'Incidents', path: '/incidents', icon: Flame, roles: null },
  { label: 'Endpoints', path: '/endpoints', icon: Server, roles: null },
  { label: 'Detection Rules', path: '/detection-rules', icon: FileCode2, roles: null },
  { label: 'Reports', path: '/reports', icon: FileText, roles: null },
  { label: 'Audit Logs', path: '/audit-logs', icon: ScrollText, roles: [ROLES.SUPER_ADMIN] },
  { label: 'User Management', path: '/users', icon: Users, roles: [ROLES.SUPER_ADMIN] },
  { label: 'Settings', path: '/settings', icon: Settings, roles: null },
];
