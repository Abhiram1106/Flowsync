import { QueryClient } from '@tanstack/react-query';
import { ApiError } from './axiosClient';
export const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 15000,
      refetchOnWindowFocus: true,
      retry: (count, error) => !(error instanceof ApiError && error.status < 500) && count < 1,
    },
    mutations: { retry: false, gcTime: 0 },
  },
});
