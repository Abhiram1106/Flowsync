import type { SearchHit } from '../../types/operations';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  Autocomplete,
  Box,
  Dialog,
  DialogContent,
  DialogTitle,
  TextField,
  Typography,
} from '@mui/material';
import { operationsApi } from '../../api/operations';
import { useDebounce } from '../../hooks/useDebounce';
import { useAuthStore } from '../../store/authStore';
import { commands, fuzzy } from './commands';
import { safeNext } from '../../utils/safeNavigation';
import { ErrorState } from '../../components/common/DataStates';
export function GlobalSearchDialog({ open, onClose }: { open: boolean; onClose: () => void }) {
  const [input, setInput] = useState('');
  const q = useDebounce(input);
  const role = useAuthStore((s) => s.user?.role);
  const navigate = useNavigate();
  const results = useQuery({
    queryKey: ['search', q],
    queryFn: ({ signal }) => operationsApi.search(q, signal),
    enabled: open && q.trim().length > 0,
  });
  const options = [
    ...commands(role)
      .filter((c) => fuzzy(c.label, input))
      .map((c) => ({ label: c.label, url: c.path, group: 'Navigate' })),
    ...Object.entries(results.data || {}).flatMap(([group, hits]) =>
      (hits as SearchHit[]).map((hit) => ({
        label: hit.title + ' · ' + hit.subtitle,
        url: hit.url,
        group,
      })),
    ),
  ];
  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="sm" aria-labelledby="search-title">
      <DialogTitle id="search-title">Search FlowSync</DialogTitle>
      <DialogContent>
        <Autocomplete
          value={null}
          isOptionEqualToValue={(a, b) => a.url === b.url && a.group === b.group}
          autoHighlight
          openOnFocus
          options={options}
          filterOptions={(v) => v}
          groupBy={(o) => o.group}
          getOptionLabel={(o) => o.label}
          inputValue={input}
          onInputChange={(_, v) => setInput(v)}
          onChange={(_, option) => {
            if (option) {
              onClose();
              setInput('');
              navigate(safeNext(option.url));
            }
          }}
          loading={results.isFetching}
          noOptionsText="No accessible resources match."
          renderOption={(props, option) => (
            <li {...props} key={option.group + option.url}>
              <Box sx={{ overflowWrap: 'anywhere' }}>{option.label}</Box>
            </li>
          )}
          renderInput={(params) => (
            <TextField
              {...params}
              autoFocus
              label="Search resources or navigate"
              inputProps={{ ...params.inputProps, maxLength: 100 }}
            />
          )}
        />
        {results.error && (
          <Box mt={2}>
            <ErrorState error={results.error} retry={results.refetch} />
          </Box>
        )}
        <Typography variant="caption" color="text.secondary" component="p" mt={2}>
          ↑ ↓ choose · Enter open · Esc close
        </Typography>
      </DialogContent>
    </Dialog>
  );
}
