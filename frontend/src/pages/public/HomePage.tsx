import { Box, Button, Container, Grid, Stack, Typography } from '@mui/material';
import { Link } from 'react-router-dom';
import { GitBranch, Activity, ShieldCheck, Bell, History, Search } from 'lucide-react';
import { ProductPreview } from '../../components/marketing/ProductPreview';
import { ArchitectureDiagram } from '../../components/marketing/ArchitectureDiagram';
import { WorkflowExample } from '../../components/marketing/WorkflowExample';
export default function HomePage() {
  return (
    <Container>
      <Box sx={{ py: { xs: 6, md: 10 }, maxWidth: 850 }}>
        <Typography color="primary" fontWeight={600} mb={2}>
          PIPELINE OBSERVABILITY
        </Typography>
        <Typography variant="h1" component="h1">
          Monitor every pipeline
          <br />
          in one place.
        </Typography>
        <Typography color="text.secondary" fontSize="1.2rem" my={3} maxWidth={640}>
          Follow GitHub Actions runs, investigate failures, and see when your pipelines recover—with
          a history you can inspect.
        </Typography>
        <Stack direction="row" gap={2}>
          <Button size="large" variant="contained" component={Link} to="/register">
            Open your workspace
          </Button>
          <Button size="large" variant="outlined" component={Link} to="/documentation">
            Read the setup guide
          </Button>
        </Stack>
      </Box>
      <ProductPreview />
      <Box py={8}>
        <Typography variant="h2" component="h2" mb={4}>
          From a failed run to a clear next step.
        </Typography>
        <Grid container spacing={4}>
          {[
            [
              GitBranch,
              'Project & pipeline inventory',
              'Group workflows by project and deployment environment.',
            ],
            [
              Activity,
              'Live run monitoring',
              'Receive status updates through an authenticated WebSocket.',
            ],
            [
              History,
              'Inspectable run history',
              'Filter persisted runs by status, branch, environment and date.',
            ],
            [
              Bell,
              'Incidents & recovery',
              'Track repeated failures, acknowledge incidents and inspect recovery.',
            ],
            [
              ShieldCheck,
              'Scoped access',
              'Keep project access owner-scoped with server-side authorization.',
            ],
            [
              Search,
              'Connected investigation',
              'Search projects, pipelines, runs and incidents in one place.',
            ],
          ].map(([Icon, title, body]) => {
            const Glyph = Icon as typeof Activity;
            return (
              <Grid item xs={12} sm={6} md={4} key={String(title)}>
                <Glyph size={24} aria-hidden />
                <Typography variant="h3" component="h3" my={2}>
                  {String(title)}
                </Typography>
                <Typography color="text.secondary">{String(body)}</Typography>
              </Grid>
            );
          })}
        </Grid>
      </Box>
      <Box py={5}>
        <Typography variant="h2" component="h2" mb={3}>
          A live view backed by persisted events
        </Typography>
        <ArchitectureDiagram />
      </Box>
      <Box py={5}>
        <Typography variant="h2" component="h2" mb={3}>
          Connect GitHub Actions
        </Typography>
        <WorkflowExample />
      </Box>
      <Box py={5} maxWidth={850}>
        <Typography variant="h2" component="h2" mb={2}>
          Health with an explanation
        </Typography>
        <Typography color="text.secondary">
          FlowSync’s internal health score combines success rate, recent results, duration change
          and failure streaks. It requires at least five completed success/failure runs. Every score
          includes its contributing factors; insufficient history stays unscored.
        </Typography>
        <Button component={Link} to="/documentation#analytics" sx={{ mt: 2 }}>
          Read the formula
        </Button>
      </Box>
      <Box py={5} maxWidth={850}>
        <Typography variant="h2" component="h2" mb={2}>
          Security across the event path
        </Typography>
        <Typography color="text.secondary">
          HMAC verification checks incoming GitHub events. Per-pipeline secrets are encrypted at
          rest. Short-lived access tokens, rotated refresh cookies and ownership checks protect your
          workspace. Production deployment requires HTTPS.
        </Typography>
      </Box>
      <Stack
        direction={{ xs: 'column', sm: 'row' }}
        gap={3}
        alignItems="center"
        justifyContent="space-between"
        sx={{ my: 6, p: 4, border: '1px solid', borderColor: 'divider', borderRadius: 2 }}
      >
        <Typography variant="h3">Make your next pipeline failure easier to investigate.</Typography>
        <Button component={Link} to="/register" variant="contained">
          Get started
        </Button>
      </Stack>
    </Container>
  );
}
