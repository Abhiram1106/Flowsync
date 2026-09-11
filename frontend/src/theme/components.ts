import type { Components, Theme } from '@mui/material';
export const components: Components<Theme> = {
  MuiButton: {
    defaultProps: { disableElevation: true },
    styleOverrides: { root: { textTransform: 'none', fontWeight: 600, minHeight: 40 } },
  },
  MuiPaper: { styleOverrides: { root: { backgroundImage: 'none' } } },
  MuiCard: { defaultProps: { variant: 'outlined' } },
  MuiTextField: { defaultProps: { size: 'small', fullWidth: true } },
  MuiChip: { defaultProps: { size: 'small' }, styleOverrides: { root: { fontWeight: 600 } } },
  MuiTableCell: { styleOverrides: { root: { padding: '12px 16px', fontSize: '0.875rem' } } },
  MuiCssBaseline: {
    styleOverrides: {
      a: { textDecorationThickness: '1px' },
      '*:focus-visible': { outline: '3px solid #85b7ff', outlineOffset: 3 },
      '@keyframes runningPulse': { '50%': { opacity: 0.45 } },
      '@media (prefers-reduced-motion: reduce)': {
        '*': { animation: 'none !important', transition: 'none !important' },
      },
    },
  },
};
