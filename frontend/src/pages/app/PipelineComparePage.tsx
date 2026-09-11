import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Autocomplete, Button, Grid, TextField, Typography } from '@mui/material';
import { pipelinesApi } from '../../api/pipelines';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { HealthScoreCard } from '../../components/pipeline/HealthScoreCard';
import { FailureStreakChip } from '../../components/pipeline/FailureStreakChip';
import { DurationRegressionAlert } from '../../components/pipeline/DurationRegressionAlert';
import { useQueryParamFilters } from '../../hooks/useQueryParamFilters';
import { useDebounce } from '../../hooks/useDebounce';
export default function PipelineComparePage() {
  const f = useQueryParamFilters();
  const ids = (f.values.ids || '').split(',').filter(Boolean).slice(0, 4);
  const [search, setSearch] = useState('');
  const debounced = useDebounce(search);
  const list = useQuery({
    queryKey: ['pipelines', 'compare-options', debounced],
    queryFn: ({ signal }) => pipelinesApi.list({ search: debounced, size: 20 }, signal),
  });
  const q = useQuery({
    queryKey: ['analytics', 'compare', ids],
    queryFn: ({ signal }) => pipelinesApi.compare(ids, signal),
    enabled: ids.length > 0,
  });
  return (
    <>
      <PageHeader
        title="Compare pipelines"
        description="Choose up to four pipelines. Scores reflect available run history."
      />
      <Autocomplete
        options={list.data?.content || []}
        getOptionLabel={(p) => p.name + ' · ' + p.environment}
        loading={list.isPending}
        inputValue={search}
        onInputChange={(_, value) => setSearch(value)}
        value={null}
        onChange={(_, p) => {
          if (p && !ids.includes(p.id) && ids.length < 4) f.set('ids', [...ids, p.id].join(','));
        }}
        disabled={ids.length === 4}
        renderInput={(params) => <TextField {...params} label="Find a pipeline to compare" />}
      />
      {list.error && <Button onClick={() => void list.refetch()}>Retry pipeline search</Button>}
      <Button onClick={f.clear} disabled={!ids.length} sx={{ my: 2 }}>
        Clear selection
      </Button>
      {ids.length ? (
        <DataState
          loading={q.isPending}
          hasData={q.data !== undefined}
          error={q.error}
          retry={q.refetch}
        >
          <Grid container spacing={3}>
            {q.data?.map((c) => (
              <Grid item xs={12} md={6} key={c.pipelineId}>
                <Typography variant="h3" mb={2}>
                  {c.pipelineName}
                </Typography>
                <HealthScoreCard health={c.analytics.health} />
                <FailureStreakChip streak={c.analytics.streak} />
                <DurationRegressionAlert regression={c.analytics.duration} />
                <Button
                  onClick={() => f.set('ids', ids.filter((id) => id !== c.pipelineId).join(','))}
                >
                  Remove {c.pipelineName}
                </Button>
              </Grid>
            ))}
          </Grid>
        </DataState>
      ) : (
        <Typography color="text.secondary">Select a pipeline to start comparing.</Typography>
      )}
    </>
  );
}
