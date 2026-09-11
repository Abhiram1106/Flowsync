import { Container, Typography, Grid, Card, CardContent, Button } from '@mui/material';
import { Link } from 'react-router-dom';
import { PageHeader } from '../../components/common/PageHeader';
export default function FeaturesPage() {
  return (
    <Container sx={{ py: 6 }}>
      <PageHeader
        title="Visibility across the pipeline lifecycle"
        description="A shared workspace for execution history, real-time alerts and incident investigation."
      />
      <Grid container spacing={3}>
        {[
          [
            'Monitor',
            'Register GitHub Actions workflows, keep environments distinct, and view queued, running and completed executions.',
          ],
          [
            'Investigate',
            'Inspect branches, commits, timing and redacted webhook metadata. Open the original run on GitHub for full build logs.',
          ],
          [
            'Respond',
            'Acknowledge repeated failures, add investigation notes and follow automatic recovery after a successful run.',
          ],
          [
            'Measure',
            'Inspect deterministic health factors, failure streaks and median-based duration regression. Missing samples remain explicitly unavailable.',
          ],
          [
            'Control',
            'Manage ownership, rotate pipeline credentials and inspect delivery metadata. Administrators manage accounts and audit activity.',
          ],
          [
            'Navigate',
            'Search accessible resources, compare up to four pipelines, and share filters as URLs.',
          ],
        ].map(([title, body]) => (
          <Grid item xs={12} md={6} key={title}>
            <Card sx={{ height: '100%' }}>
              <CardContent>
                <Typography variant="h3" mb={2}>
                  {title}
                </Typography>
                <Typography color="text.secondary">{body}</Typography>
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>
      <Button component={Link} to="/documentation" sx={{ mt: 3 }}>
        Connect your first workflow
      </Button>
    </Container>
  );
}
