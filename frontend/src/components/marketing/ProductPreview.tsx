import { Alert, Grid, Paper, Stack, Typography } from '@mui/material';
import { StatCard } from '../common/StatCard';
import { PipelineStatusBadge, EnvironmentBadge } from '../common/StatusBadges';
export function ProductPreview() {
  return (
    <Paper variant="outlined" sx={{ p: { xs: 2, md: 3 } }}>
      <Alert severity="info" sx={{ mb: 3 }}>
        Illustrative product preview · example data, not live pipeline activity
      </Alert>
      <Grid container spacing={2}>
        <Grid item xs={12} sm={4}>
          <StatCard label="Example projects" value={3} />
        </Grid>
        <Grid item xs={12} sm={4}>
          <StatCard label="Example successful runs" value={18} />
        </Grid>
        <Grid item xs={12} sm={4}>
          <StatCard label="Example failed runs" value={2} />
        </Grid>
      </Grid>
      <Stack direction={{ xs: 'column', sm: 'row' }} alignItems={{ sm: 'center' }} gap={2} mt={3}>
        <Typography variant="h4" mr="auto">
          Example / Backend CI
        </Typography>
        <EnvironmentBadge environment="STAGING" />
        <PipelineStatusBadge status="IN_PROGRESS" />
      </Stack>
    </Paper>
  );
}
