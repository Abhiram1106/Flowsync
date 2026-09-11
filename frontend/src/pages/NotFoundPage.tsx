import { Button, Container } from '@mui/material';
import { Link } from 'react-router-dom';
import { EmptyState } from '../components/common/DataStates';
export default function NotFoundPage() {
  return (
    <Container sx={{ py: 8 }}>
      <EmptyState
        title="404 · Page not found"
        description="This address does not match a FlowSync page."
        action={
          <Button component={Link} to="/">
            Go to FlowSync
          </Button>
        }
      />
    </Container>
  );
}
