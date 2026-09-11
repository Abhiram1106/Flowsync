import { Alert, Button, Container, Typography } from '@mui/material';
export function RouteErrorBoundary() {
  return (
    <Container sx={{ py: 8 }}>
      <Typography variant="h2" component="h1" mb={2}>
        Unable to open this page
      </Typography>
      <Alert severity="error">
        A page or connection error occurred. Your data has not been changed.
      </Alert>
      <Button onClick={() => window.location.reload()} sx={{ mt: 2 }}>
        Reload page
      </Button>
    </Container>
  );
}
