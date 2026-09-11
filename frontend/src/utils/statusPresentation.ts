import {
  CheckCircle2,
  XCircle,
  LoaderCircle,
  Clock3,
  CircleSlash,
  SkipForward,
  CircleHelp,
} from 'lucide-react';
import type { PipelineStatus } from '../types/monitoring';
export const statusPresentation = {
  SUCCESS: { label: 'Succeeded', color: 'success', icon: CheckCircle2 },
  FAILED: { label: 'Failed', color: 'error', icon: XCircle },
  IN_PROGRESS: { label: 'In progress', color: 'info', icon: LoaderCircle },
  QUEUED: { label: 'Queued', color: 'warning', icon: Clock3 },
  CANCELLED: { label: 'Cancelled', color: 'default', icon: CircleSlash },
  SKIPPED: { label: 'Skipped', color: 'default', icon: SkipForward },
  UNKNOWN: { label: 'Unknown', color: 'default', icon: CircleHelp },
} as const;
export function presentStatus(value: string) {
  return statusPresentation[value as PipelineStatus] || statusPresentation.UNKNOWN;
}
