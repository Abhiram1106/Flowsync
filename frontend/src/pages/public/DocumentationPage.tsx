import { Alert, Container, Stack, Typography, Link } from '@mui/material';
import { env } from '../../config/env';
import { PageHeader } from '../../components/common/PageHeader';
import { WorkflowExample } from '../../components/marketing/WorkflowExample';
import { ArchitectureDiagram } from '../../components/marketing/ArchitectureDiagram';
export default function DocumentationPage() {
  return (
    <Container maxWidth="md" sx={{ py: 6 }}>
      <PageHeader
        title="FlowSync documentation"
        description="Connect a workflow, inspect its events, and respond to failures."
      />
      <Stack gap={4}>
        <section>
          <Typography variant="h3" component="h2" mb={2}>
            1. Create a workspace
          </Typography>
          <Typography>
            Register an account, create a project, then register a pipeline using the repository
            owner, repository name and the workflow’s exact name or file path. Select its
            environment. The first account on a new installation becomes an administrator.
          </Typography>
        </section>
        <section>
          <Typography variant="h3" component="h2" mb={2}>
            2. Configure GitHub
          </Typography>
          <WorkflowExample />
        </section>
        <section>
          <Typography variant="h3" component="h2" mb={2}>
            3. Follow the run
          </Typography>
          <Typography>
            Push a commit or dispatch the workflow in GitHub. Open Pipeline details and enable live
            alerts. Run history includes status, timing, branch, commit and external run links. The
            logs tab contains redacted event metadata, not the GitHub console output.
          </Typography>
        </section>
        <section id="analytics">
          <Typography variant="h3" component="h2" mb={2}>
            Health, regression and incidents
          </Typography>
          <Typography>
            Health uses the last 20 SUCCESS/FAILED runs within 30 days, with at least 5 samples. The
            score is 55 × success rate + 25 × recent-five success rate + 20 × duration factor − 5 ×
            min(failure streak, 5), clamped to 0–100. Duration factor is 1, 0.6, 0.3 or 0 for ratios
            up to 1.10, 1.25, 1.50 or higher. A missing duration baseline uses factor 1 for scoring
            only.
          </Typography>
          <Typography mt={2}>
            Duration regression compares the latest three successful durations with the median of
            successful runs ranked 4–23, requiring five baseline samples. An increase of at least
            50% and 30 seconds raises a flag. Three consecutive failures open an incident by
            default; success resolves it automatically.
          </Typography>
        </section>
        <section>
          <Typography variant="h3" component="h2" mb={2}>
            Security and deployment
          </Typography>
          <Typography>
            Use same-site HTTPS for the frontend and API. Access tokens stay in browser memory.
            Refresh tokens use Secure, HttpOnly, SameSite=Strict cookies. Logout revokes the session
            family. WebSocket connections use single-use tickets; every subscription is authorized
            by the server. Never put secrets into source code or support screenshots.
          </Typography>
          <Alert severity="info" sx={{ mt: 2 }}>
            The rate limiter and live connection registry are in memory. This deployment targets one
            backend instance. Email/Slack delivery and full GitHub console streaming are not
            provided.
          </Alert>
          <Link
            href={env.apiUrl.replace(/\/api$/, '') + '/swagger-ui.html'}
            target="_blank"
            rel="noopener noreferrer"
            sx={{ display: 'inline-block', mt: 2 }}
          >
            Open this installation’s API reference
          </Link>
        </section>
        <ArchitectureDiagram />
      </Stack>
    </Container>
  );
}
