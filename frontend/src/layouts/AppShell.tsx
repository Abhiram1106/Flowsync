import { useState, useEffect } from 'react';
import { Outlet } from 'react-router-dom';
import { Alert, Box, Drawer, Link } from '@mui/material';
import { Sidebar } from '../components/layout/Sidebar';
import { TopBar } from '../components/layout/TopBar';
import { Breadcrumbs } from '../components/layout/Breadcrumbs';
import { ConnectionStatus } from '../components/layout/ConnectionStatus';
import { SearchCommandPalette } from '../features/search/SearchCommandPalette';
import { useWsStore } from '../store/wsStore';
export default function AppShell() {
  const [drawer, setDrawer] = useState(false);
  const [online, setOnline] = useState(navigator.onLine);
  const message = useWsStore((s) => s.message);
  useEffect(() => {
    const update = () => setOnline(navigator.onLine);
    window.addEventListener('online', update);
    window.addEventListener('offline', update);
    return () => {
      window.removeEventListener('online', update);
      window.removeEventListener('offline', update);
    };
  }, []);
  return (
    <Box sx={{ display: 'flex', minHeight: '100vh' }}>
      <Link
        href="#main-content"
        sx={{
          position: 'absolute',
          left: -10000,
          '&:focus': { left: 16, top: 8, zIndex: 1500, bgcolor: 'background.paper', p: 2 },
        }}
      >
        Skip to content
      </Link>
      <Box
        sx={{
          width: 248,
          flexShrink: 0,
          display: { xs: 'none', md: 'block' },
          borderRight: '1px solid',
          borderColor: 'divider',
        }}
      >
        <Box sx={{ position: 'sticky', top: 0, height: '100vh' }}>
          <Sidebar />
        </Box>
      </Box>
      <Drawer
        open={drawer}
        onClose={() => setDrawer(false)}
        ModalProps={{ keepMounted: true }}
        PaperProps={{ sx: { width: 264 } }}
      >
        <Sidebar onNavigate={() => setDrawer(false)} />
      </Drawer>
      <Box sx={{ flex: 1, minWidth: 0 }}>
        <TopBar onMenu={() => setDrawer(true)} />
        {!online && (
          <Alert severity="warning">
            Offline · previously loaded data may be stale. Reconnect to synchronize.
          </Alert>
        )}
        <Box sx={{ display: { xs: 'block', sm: 'none' }, px: 2, pt: 2 }}>
          <ConnectionStatus />
        </Box>
        <Box
          component="main"
          id="main-content"
          tabIndex={-1}
          sx={{ p: { xs: 2, md: 4 }, maxWidth: 1680, mx: 'auto' }}
        >
          <Breadcrumbs />
          <Outlet />
        </Box>
      </Box>
      <Box
        aria-live="polite"
        role="status"
        sx={{
          position: 'absolute',
          width: 1,
          height: 1,
          overflow: 'hidden',
          clipPath: 'inset(50%)',
        }}
      >
        {message}
      </Box>
      <SearchCommandPalette />
    </Box>
  );
}
