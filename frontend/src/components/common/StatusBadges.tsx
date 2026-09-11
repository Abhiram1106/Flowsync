import { Chip } from '@mui/material';
import type { PipelineStatus } from '../../types/monitoring';
import type { Environment } from '../../types/resources';
import { presentStatus } from '../../utils/statusPresentation';
export function PipelineStatusBadge({ status }: { status: PipelineStatus }) {
  const p = presentStatus(status);
  const Icon = p.icon;
  return (
    <Chip
      label={p.label}
      icon={<Icon size={15} />}
      color={p.color}
      variant="outlined"
      aria-label={'Pipeline ' + p.label.toLowerCase()}
      sx={
        status === 'IN_PROGRESS'
          ? { '& svg': { animation: 'runningPulse 2s ease-in-out infinite' } }
          : undefined
      }
    />
  );
}
export const RunStatusBadge = PipelineStatusBadge;
export function EnvironmentBadge({ environment }: { environment: Environment }) {
  return <Chip variant="outlined" label={environment.toLowerCase()} />;
}
export function HealthBandChip({ band }: { band: string }) {
  return (
    <Chip
      label={band.toLowerCase().replaceAll('_', ' ')}
      color={
        band === 'CRITICAL'
          ? 'error'
          : band === 'WARNING'
            ? 'warning'
            : band === 'INSUFFICIENT_DATA'
              ? 'default'
              : 'success'
      }
      variant="outlined"
    />
  );
}
