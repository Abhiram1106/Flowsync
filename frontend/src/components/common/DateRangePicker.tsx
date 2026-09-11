import { Stack, TextField } from '@mui/material';
export function DateRangePicker({
  values,
  set,
}: {
  values: Record<string, string>;
  set: (key: string, value: string) => void;
}) {
  return (
    <Stack direction={{ xs: 'column', sm: 'row' }} gap={2} mb={2}>
      {['from', 'to'].map((key) => (
        <TextField
          key={key}
          type="date"
          label={key === 'from' ? 'From (UTC, inclusive)' : 'To (UTC, exclusive)'}
          InputLabelProps={{ shrink: true }}
          value={values[key]?.slice(0, 10) || ''}
          onChange={(e) => set(key, e.target.value ? e.target.value + 'T00:00:00Z' : '')}
        />
      ))}
    </Stack>
  );
}
