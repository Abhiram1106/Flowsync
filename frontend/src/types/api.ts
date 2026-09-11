export interface Envelope<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}
export interface ApiFailure {
  success: false;
  message: string;
  errorCode: string;
  timestamp: string;
  path: string;
  correlationId: string | null;
  fieldErrors?: { field: string; message: string }[];
}
export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
}
export type Params = Record<string, string | number | boolean | undefined>;
export type Json = null | boolean | number | string | Json[] | { [key: string]: Json };
