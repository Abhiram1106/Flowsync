import { useState } from 'react';
import { Avatar, IconButton, Menu, MenuItem } from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../hooks/useAuth';
export function UserMenu() {
  const [anchor, setAnchor] = useState<HTMLElement | null>(null);
  const auth = useAuth();
  const navigate = useNavigate();
  return (
    <>
      <IconButton
        aria-label="Account menu"
        aria-haspopup="menu"
        aria-expanded={!!anchor}
        onClick={(e) => setAnchor(e.currentTarget)}
      >
        <Avatar sx={{ width: 32, height: 32, fontSize: 14 }}>
          {auth.user?.name.slice(0, 1).toUpperCase()}
        </Avatar>
      </IconButton>
      <Menu anchorEl={anchor} open={!!anchor} onClose={() => setAnchor(null)}>
        <MenuItem
          onClick={() => {
            setAnchor(null);
            navigate('/profile');
          }}
        >
          Your profile
        </MenuItem>
        <MenuItem
          onClick={() => {
            setAnchor(null);
            navigate('/settings');
          }}
        >
          Settings
        </MenuItem>
        <MenuItem
          onClick={() => {
            setAnchor(null);
            void auth
              .logout()
              .catch(() => undefined)
              .finally(() => navigate('/login', { replace: true }));
          }}
        >
          Sign out
        </MenuItem>
      </Menu>
    </>
  );
}
