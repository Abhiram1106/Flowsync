import { create } from 'zustand';
export type ThemeMode = 'dark' | 'light' | 'system';
function read(): ThemeMode {
  try {
    const v = localStorage.getItem('flowsync.theme');
    return v === 'light' || v === 'dark' ? v : 'system';
  } catch {
    return 'system';
  }
}
export const useThemeStore = create<{ mode: ThemeMode; setMode: (mode: ThemeMode) => void }>(
  (set) => ({
    mode: read(),
    setMode: (mode) => {
      try {
        localStorage.setItem('flowsync.theme', mode);
      } catch {
        /* Device preferences are optional. */
      }
      set({ mode });
    },
  }),
);
