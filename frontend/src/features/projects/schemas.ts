import { z } from 'zod';
export const projectSchema = z.object({
  name: z.string().trim().min(1, 'Enter a project name.').max(100),
  description: z.string().max(2000),
  repositoryUrl: z
    .string()
    .max(500)
    .refine((v) => !v || /^https:\/\/[^\s]+$/.test(v), 'Use an HTTPS URL.'),
  isActive: z.boolean(),
});
