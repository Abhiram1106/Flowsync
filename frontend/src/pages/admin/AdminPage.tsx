import { Grid, Card, CardContent, Typography, Button } from '@mui/material';
import { Link } from 'react-router-dom';
import { PageHeader } from '../../components/common/PageHeader';
export default function AdminPage() {
  return (
    <>
      <PageHeader
        title="Administration"
        description="Account controls and installation visibility."
      />
      <Grid container spacing={3}>
        {[
          ['Users', 'Enable accounts and manage administrator access.', '/admin/users'],
          [
            'Audit trail',
            'Inspect recorded administrative and resource actions.',
            '/admin/audit-logs',
          ],
          [
            'System health',
            'Check database connectivity, ingestion counters and live sessions.',
            '/admin/system-health',
          ],
        ].map(([title, body, url]) => (
          <Grid item xs={12} md={4} key={url}>
            <Card>
              <CardContent>
                <Typography variant="h3">{title}</Typography>
                <Typography color="text.secondary" my={2}>
                  {body}
                </Typography>
                <Button component={Link} to={url}>
                  Open {title.toLowerCase()}
                </Button>
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>
    </>
  );
}
