import { useEffect, useMemo } from 'react';
import { RouterProvider } from 'react-router-dom';
import { QueryClientProvider } from '@tanstack/react-query';
import { CssBaseline, ThemeProvider, useMediaQuery } from '@mui/material';
import { queryClient } from './api/queryClient';
import { refreshSession } from './api/axiosClient';
import { useAuthStore } from './store/authStore';
import { useThemeStore } from './store/themeStore';
import { buildTheme } from './theme/theme';
import { router } from './routes/router';
import { ToastProvider } from './components/common/ToastProvider';
import { WebSocketProvider } from './features/realtime/WebSocketProvider';
export default function App() {
  const mode = useThemeStore((s) => s.mode);
  const prefersLight = useMediaQuery('(prefers-color-scheme: light)');
  const theme = useMemo(
    () => buildTheme(mode === 'system' ? (prefersLight ? 'light' : 'dark') : mode),
    [mode, prefersLight],
  );
  useEffect(() => {
    void refreshSession().catch(() => undefined);
    return useAuthStore.subscribe((state, previous) => {
      if (state.user?.id !== previous.user?.id) {
        void queryClient.cancelQueries();
        queryClient.clear();
      }
    });
  }, []);
  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <QueryClientProvider client={queryClient}>
        <ToastProvider>
          <WebSocketProvider>
            <RouterProvider router={router} />
          </WebSocketProvider>
        </ToastProvider>
      </QueryClientProvider>
    </ThemeProvider>
  );
}
