import { Breadcrumbs as MuiBreadcrumbs, Link, Typography } from '@mui/material';
import { Link as RouterLink, useLocation } from 'react-router-dom';
import { navigation } from '../../routes/routeManifest';
export function Breadcrumbs() {
  const location = useLocation();
  const part = location.pathname.split('/')[1];
  const parent = navigation.find((n) => n.path === '/' + part);
  return (
    <MuiBreadcrumbs aria-label="Breadcrumb" sx={{ mb: 3 }}>
      <Link component={RouterLink} to="/dashboard" color="inherit" underline="hover">
        Workspace
      </Link>
      {parent && location.pathname !== parent.path ? (
        <Link component={RouterLink} to={parent.path} color="inherit">
          {parent.label}
        </Link>
      ) : null}
      <Typography color="text.secondary">
        {parent && location.pathname === parent.path
          ? parent.label
          : part === 'admin'
            ? 'Administration'
            : 'Details'}
      </Typography>
    </MuiBreadcrumbs>
  );
}
