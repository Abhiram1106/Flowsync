import { Button } from '@mui/material';
import { Link } from 'react-router-dom';
import { EmptyState } from '../components/common/DataStates';
export default function ForbiddenPage() {
  return (
    <EmptyState
      title="403 · Administrator access required"
      description="Your account does not have permission to view this page."
      action={
        <Button component={Link} to="/dashboard">
          Back to dashboard
        </Button>
      }
    />
  );
}
