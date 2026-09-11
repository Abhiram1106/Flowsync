import {
  Box,
  Button,
  Divider,
  List,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Typography,
} from '@mui/material';
import { NavLink, Link } from 'react-router-dom';
import {
  LayoutDashboard,
  Folder,
  GitBranch,
  History,
  TriangleAlert,
  Layers,
  Bell,
  Webhook,
  Settings,
} from 'lucide-react';
import { navigation } from '../../routes/routeManifest';
import { useAuthStore } from '../../store/authStore';
const icons = {
  overview: LayoutDashboard,
  projects: Folder,
  pipelines: GitBranch,
  runs: History,
  incidents: TriangleAlert,
  environments: Layers,
  notifications: Bell,
  webhooks: Webhook,
  settings: Settings,
};
export function Sidebar({ onNavigate }: { onNavigate?: () => void }) {
  const admin = useAuthStore((s) => s.user?.role) === 'ADMIN';
  return (
    <Box
      component="nav"
      aria-label="Workspace navigation"
      sx={{ p: 2, height: '100%', display: 'flex', flexDirection: 'column' }}
    >
      <Typography
        component={Link}
        to="/dashboard"
        variant="h3"
        sx={{ p: 2, mb: 2, textDecoration: 'none', color: 'text.primary' }}
      >
        FlowSync <span style={{ color: '#85b7ff' }}>/</span>
      </Typography>
      <Typography variant="caption" color="text.secondary" sx={{ px: 2, mb: 1 }}>
        WORKSPACE
      </Typography>
      <List>
        {navigation.map((item) => {
          const Icon = icons[item.icon];
          return (
            <ListItemButton
              key={item.path}
              component={NavLink}
              to={item.path}
              onClick={onNavigate}
              sx={{
                borderRadius: 1,
                mb: 0.5,
                '&.active': { bgcolor: 'action.selected', color: 'primary.main' },
              }}
            >
              <ListItemIcon sx={{ minWidth: 36, color: 'inherit' }}>
                <Icon size={19} />
              </ListItemIcon>
              <ListItemText primary={item.label} />
            </ListItemButton>
          );
        })}
      </List>
      {admin && (
        <>
          <Divider sx={{ my: 2 }} />
          <Button component={Link} to="/admin" onClick={onNavigate}>
            Administration
          </Button>
        </>
      )}
      <Box sx={{ mt: 'auto', p: 2 }}>
        <Typography variant="caption" color="text.secondary">
          GitHub Actions monitoring
        </Typography>
        <Button component={Link} to="/documentation">
          Help & documentation
        </Button>
      </Box>
    </Box>
  );
}
