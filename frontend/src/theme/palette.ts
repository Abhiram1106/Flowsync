import type { PaletteOptions } from '@mui/material';
export function palette(mode: 'dark' | 'light'): PaletteOptions {
  return {
    mode,
    primary: { main: mode === 'dark' ? '#85b7ff' : '#245cb2' },
    background: {
      default: mode === 'dark' ? '#10151f' : '#f3f5f8',
      paper: mode === 'dark' ? '#19212e' : '#ffffff',
    },
    text: {
      primary: mode === 'dark' ? '#edf2fa' : '#152237',
      secondary: mode === 'dark' ? '#b1bdcf' : '#526078',
    },
    success: { main: mode === 'dark' ? '#6cdaa6' : '#187343' },
    error: { main: mode === 'dark' ? '#ff969e' : '#b82639' },
    warning: { main: mode === 'dark' ? '#f2c267' : '#835600' },
    info: { main: mode === 'dark' ? '#85b7ff' : '#245cb2' },
    divider: mode === 'dark' ? '#303d50' : '#d7dee8',
  };
}
