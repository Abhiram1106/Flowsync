import { Button, MenuItem, Stack, TextField } from '@mui/material';
import { useEffect, useState, useRef } from 'react';
import { useDebounce } from '../../hooks/useDebounce';
export interface FilterOption {
  name: string;
  label: string;
  options: readonly string[];
}
export function FilterBar({
  values,
  set,
  clear,
  filters = [],
  search = true,
}: {
  values: Record<string, string>;
  set: (name: string, value: string) => void;
  clear: () => void;
  filters?: FilterOption[];
  search?: boolean;
}) {
  const [text, setText] = useState(values.search || '');
  const debounced = useDebounce(text);
  const latest = useRef({ set, search: values.search });
  latest.current = { set, search: values.search };
  useEffect(() => {
    if (debounced !== (latest.current.search || '')) latest.current.set('search', debounced);
  }, [debounced]);
  useEffect(() => {
    setText(values.search || '');
  }, [values.search]);
  return (
    <Stack direction={{ xs: 'column', sm: 'row' }} gap={2} mb={3} flexWrap="wrap">
      {search && (
        <TextField
          label="Search"
          value={text}
          inputProps={{ maxLength: 100 }}
          onChange={(e) => setText(e.target.value)}
          sx={{ flex: 2, minWidth: 180 }}
        />
      )}
      {filters.map((f) => (
        <TextField
          select
          key={f.name}
          label={f.label}
          value={values[f.name] || ''}
          onChange={(e) => set(f.name, e.target.value)}
          sx={{ flex: 1, minWidth: 160 }}
        >
          <MenuItem value="">All</MenuItem>
          {f.options.map((o) => (
            <MenuItem key={o} value={o}>
              {o.replaceAll('_', ' ').toLowerCase()}
            </MenuItem>
          ))}
        </TextField>
      ))}
      {Object.keys(values).some((k) => k !== 'page') && (
        <Button
          onClick={() => {
            setText('');
            clear();
          }}
        >
          Clear filters
        </Button>
      )}
    </Stack>
  );
}
