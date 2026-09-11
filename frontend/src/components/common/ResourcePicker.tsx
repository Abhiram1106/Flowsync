import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Autocomplete, Stack, TextField } from '@mui/material';
import { projectsApi } from '../../api/projects';
import { pipelinesApi } from '../../api/pipelines';
import { useDebounce } from '../../hooks/useDebounce';
import { ErrorState } from './DataStates';

export function ResourcePicker({
  kind,
  value,
  onChange,
}: {
  kind: 'project' | 'pipeline';
  value: string;
  onChange: (id: string) => void;
}) {
  const [search, setSearch] = useState<string | null>(null);
  const debounced = useDebounce(search || '');
  const query = useQuery({
    queryKey: [kind === 'project' ? 'projects' : 'pipelines', 'picker', debounced],
    queryFn: async ({ signal }) => {
      const page =
        kind === 'project'
          ? await projectsApi.list({ search: debounced, size: 20 }, signal)
          : await pipelinesApi.list({ search: debounced, size: 20 }, signal);
      return page.content.map((item) => ({ id: item.id, name: item.name }));
    },
  });
  const options = query.data || [];
  const selected =
    options.find((item) => item.id === value) || (value ? { id: value, name: value } : null);
  return (
    <Stack sx={{ flex: 1, minWidth: 180 }} gap={1}>
      <Autocomplete
        options={
          selected && !options.some((o) => o.id === selected.id) ? [selected, ...options] : options
        }
        value={selected}
        inputValue={search ?? selected?.name ?? ''}
        onInputChange={(_, text, reason) => {
          if (reason === 'input') setSearch(text);
        }}
        onChange={(_, item) => {
          onChange(item?.id || '');
          setSearch(null);
        }}
        isOptionEqualToValue={(a, b) => a.id === b.id}
        getOptionLabel={(item) => item.name}
        filterOptions={(items) => items}
        loading={query.isFetching}
        renderInput={(props) => (
          <TextField
            {...props}
            label={kind === 'project' ? 'Project' : 'Pipeline'}
            helperText={
              value ? 'Selected: ' + (selected?.name || value) : 'All accessible ' + kind + 's'
            }
          />
        )}
      />
      {query.error && <ErrorState error={query.error} retry={query.refetch} />}
    </Stack>
  );
}
