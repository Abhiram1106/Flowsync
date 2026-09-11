import { Link } from 'react-router-dom';
import { Button, Card, CardContent, Chip, Stack, Typography } from '@mui/material';
import type { Project } from '../../types/resources';
import { ResponsiveDataTable } from '../common/ResponsiveDataTable';
import { RelativeTimestamp } from '../common/RelativeTimestamp';
export function ProjectCard({ project }: { project: Project }) {
  return (
    <Card>
      <CardContent>
        <Typography variant="h3">{project.name}</Typography>
        <Typography color="text.secondary" my={2}>
          {project.description || 'No description provided.'}
        </Typography>
        <Stack direction="row" gap={2}>
          <Chip label={project.isActive ? 'Active' : 'Disabled'} />
          <Typography>{project.pipelineCount} pipelines</Typography>
        </Stack>
        <Button component={Link} to={'/projects/' + project.id} sx={{ mt: 2 }}>
          Open project
        </Button>
      </CardContent>
    </Card>
  );
}
export function ProjectTable({ projects }: { projects: Project[] }) {
  return (
    <ResponsiveDataTable
      rows={projects}
      rowKey={(p) => p.id}
      caption="Projects and recent activity"
      columns={[
        {
          label: 'Project',
          render: (p) => (
            <>
              <Button component={Link} to={'/projects/' + p.id}>
                {p.name}
              </Button>
              <Typography variant="body2" color="text.secondary">
                {p.description || 'No description'}
              </Typography>
            </>
          ),
        },
        {
          label: 'Status',
          render: (p) => <Chip label={p.isActive ? 'Active' : 'Disabled'} variant="outlined" />,
        },
        { label: 'Pipelines', render: (p) => p.pipelineCount },
        {
          label: 'Environments',
          render: (p) => p.environments.join(', ').toLowerCase() || 'No pipelines',
        },
        { label: 'Last activity', render: (p) => <RelativeTimestamp value={p.lastActivityAt} /> },
      ]}
    />
  );
}
