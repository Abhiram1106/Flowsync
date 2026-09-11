import { createTheme } from '@mui/material';
import { palette } from './palette';
import { components } from './components';
export function buildTheme(mode: 'dark' | 'light') {
  return createTheme({
    palette: palette(mode),
    components,
    shape: { borderRadius: 10 },
    spacing: 8,
    typography: {
      fontFamily: 'Inter, system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif',
      h1: {
        fontSize: 'clamp(2.3rem,5vw,4rem)',
        fontWeight: 750,
        lineHeight: 1.12,
        letterSpacing: '-0.04em',
      },
      h2: { fontSize: '2rem', fontWeight: 700 },
      h3: { fontSize: '1.4rem', fontWeight: 650 },
      h4: { fontSize: '1.2rem', fontWeight: 650 },
      h5: { fontSize: '1.1rem', fontWeight: 650 },
      h6: { fontSize: '1rem', fontWeight: 650 },
      body1: { fontSize: '1rem' },
      body2: { fontSize: '0.875rem' },
      caption: { fontSize: '0.8125rem' },
    },
  });
}
