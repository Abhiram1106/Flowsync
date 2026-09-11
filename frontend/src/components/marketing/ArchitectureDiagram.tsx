import { Box, Paper, Typography, Grid } from '@mui/material';
export function ArchitectureDiagram() {
  return (
    <Box aria-label="GitHub sends signed events to Spring Boot. Spring Boot persists to MongoDB and exposes REST and WebSocket to React.">
      <Grid container spacing={2}>
        {[
          [
            '01',
            'GitHub Actions',
            'Signed workflow_run events or token-authenticated workflow reports',
          ],
          [
            '02',
            'Spring Boot API',
            'Signature verification, run persistence and incident evaluation',
          ],
          ['03', 'MongoDB', 'Projects, runs, redacted logs, incidents and notifications'],
          ['04', 'React workspace', 'REST queries and ticket-authenticated live alerts'],
        ].map(([n, title, body]) => (
          <Grid item xs={12} sm={6} key={n}>
            <Paper variant="outlined" sx={{ p: 3, height: '100%' }}>
              <Typography color="primary" variant="caption">
                {n}
              </Typography>
              <Typography variant="h3" my={1}>
                {title}
              </Typography>
              <Typography color="text.secondary">{body}</Typography>
            </Paper>
          </Grid>
        ))}
      </Grid>
    </Box>
  );
}
