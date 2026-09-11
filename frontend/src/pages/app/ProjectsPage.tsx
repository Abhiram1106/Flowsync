import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Button } from '@mui/material';
import { projectsApi } from '../../api/projects';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { FilterBar } from '../../components/common/FilterBar';
import { PageControls } from '../../components/common/ResponsiveDataTable';
import { ProjectTable } from '../../components/project/ProjectViews';
import { ProjectFormDialog } from '../../features/projects/ProjectFormDialog';
import { useQueryParamFilters } from '../../hooks/useQueryParamFilters';
export default function ProjectsPage() {
  const [create, setCreate] = useState(false);
  const f = useQueryParamFilters();
  const q = useQuery({
    queryKey: ['projects', 'list', f.values],
    queryFn: ({ signal }) =>
      projectsApi.list({ search: f.values.search, page: f.page, size: 20 }, signal),
  });
  return (
    <>
      <PageHeader
        title="Projects"
        description="Group your workflows and monitor their activity."
        actions={
          <>
            <Button onClick={() => void q.refetch()}>Refresh</Button>
            <Button variant="contained" onClick={() => setCreate(true)}>
              Create project
            </Button>
          </>
        }
      />
      <FilterBar {...f} />
      <DataState
        loading={q.isPending}
        hasData={q.data !== undefined}
        error={q.error}
        retry={q.refetch}
        empty={q.data?.content.length === 0}
        emptyMessage="No projects found. Create your first project or change your search."
        action={<Button onClick={() => setCreate(true)}>Create project</Button>}
      >
        {q.data && <ProjectTable projects={q.data.content} />}
      </DataState>
      <PageControls data={q.data} onPage={(p) => f.set('page', String(p))} />
      {create && <ProjectFormDialog onClose={() => setCreate(false)} />}
    </>
  );
}
