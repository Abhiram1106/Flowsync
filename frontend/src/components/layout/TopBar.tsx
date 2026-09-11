import { AppBar, Toolbar, IconButton, Button, Box } from '@mui/material';
import { Menu, Search } from 'lucide-react';
import { usePaletteStore } from '../../store/paletteStore';
import { NotificationBell } from './NotificationBell';
import { ConnectionStatus } from './ConnectionStatus';
import { UserMenu } from './UserMenu';
export function TopBar({ onMenu }: { onMenu: () => void }) {
  const setOpen = usePaletteStore((s) => s.setOpen);
  return (
    <AppBar
      position="sticky"
      color="default"
      elevation={0}
      sx={{ borderBottom: '1px solid', borderColor: 'divider' }}
    >
      <Toolbar sx={{ gap: 1 }}>
        <IconButton aria-label="Open navigation" onClick={onMenu} sx={{ display: { md: 'none' } }}>
          <Menu size={22} />
        </IconButton>
        <Button
          startIcon={<Search size={18} />}
          onClick={() => setOpen(true)}
          sx={{ mr: 'auto', color: 'text.secondary' }}
        >
          Search
          <Box component="span" sx={{ display: { xs: 'none', sm: 'inline' }, ml: 2, fontSize: 12 }}>
            Ctrl / ⌘ K
          </Box>
        </Button>
        <Box sx={{ display: { xs: 'none', sm: 'block' } }}>
          <ConnectionStatus />
        </Box>
        <NotificationBell />
        <UserMenu />
      </Toolbar>
    </AppBar>
  );
}
