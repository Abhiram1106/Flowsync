import { create } from 'zustand';
export type ConnectionState = 'CONNECTING' | 'LIVE' | 'RECONNECTING' | 'OFFLINE';
export const useWsStore = create<{
  state: ConnectionState;
  message: string;
  setState: (state: ConnectionState) => void;
  announce: (message: string) => void;
}>((set) => ({
  state: 'OFFLINE',
  message: '',
  setState: (state) => set({ state }),
  announce: (message) => set({ message }),
}));
