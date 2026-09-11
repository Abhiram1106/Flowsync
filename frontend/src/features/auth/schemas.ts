import { z } from 'zod';
const email = z.string().trim().email('Enter a valid email address.').max(254);
const password = z
  .string()
  .min(10, 'Use at least 10 characters.')
  .max(72)
  .refine((v) => new TextEncoder().encode(v).length <= 72, 'Use at most 72 UTF-8 bytes.');
export const loginSchema = z.object({
  email,
  password: z.string().min(1, 'Enter your password.').max(72),
});
export const registerSchema = z
  .object({
    name: z.string().trim().min(1, 'Enter your name.').max(100),
    email,
    password,
    confirmPassword: z.string(),
  })
  .refine((v) => v.password === v.confirmPassword, {
    path: ['confirmPassword'],
    message: 'Passwords do not match.',
  });
