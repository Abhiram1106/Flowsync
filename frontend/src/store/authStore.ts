import { create } from 'zustand';
import type { Session, User } from '../types/auth';
interface AuthState {
  token: string | null;
  user: User | null;
  ready: boolean;
  generation: number;
  setSession: (session: Session) => void;
  clear: () => void;
  markReady: () => void;
}
export const useAuthStore = create<AuthState>((set) => ({
  token: null,
  user: null,
  ready: false,
  generation: 0,
  setSession: (session) =>
    set((s) => ({
      token: session.accessToken,
      user: session.user,
      ready: true,
      generation: s.generation + 1,
    })),
  clear: () => set((s) => ({ token: null, user: null, ready: true, generation: s.generation + 1 })),
  markReady: () => set({ ready: true }),
}));
