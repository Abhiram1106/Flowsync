import { createContext, useContext, useState, useCallback, type ReactNode } from 'react';
import { Alert, Snackbar } from '@mui/material';
const Context = createContext<(message: string, severity?: 'success' | 'error' | 'info') => void>(
  () => undefined,
);
export function ToastProvider({ children }: { children: ReactNode }) {
  const [toast, setToast] = useState<{
    message: string;
    severity: 'success' | 'error' | 'info';
  } | null>(null);
  const show = useCallback(
    (message: string, severity: 'success' | 'error' | 'info' = 'success') =>
      setToast({ message, severity }),
    [],
  );
  return (
    <Context.Provider value={show}>
      {children}
      <Snackbar open={!!toast} autoHideDuration={6000} onClose={() => setToast(null)}>
        <Alert severity={toast?.severity} onClose={() => setToast(null)}>
          {toast?.message}
        </Alert>
      </Snackbar>
    </Context.Provider>
  );
}
export const useToast = () => useContext(Context);
