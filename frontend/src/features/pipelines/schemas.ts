import { z } from 'zod';
import { ENVIRONMENTS } from '../../config/constants';
export const pipelineSchema = z.object({
  name: z.string().trim().min(1, 'Enter a pipeline name.').max(100),
  provider: z.literal('GITHUB_ACTIONS'),
  repositoryOwner: z
    .string()
    .min(1)
    .max(100)
    .regex(/^[A-Za-z0-9_.-]+$/, 'Use a repository owner name.'),
  repositoryName: z
    .string()
    .min(1)
    .max(100)
    .regex(/^[A-Za-z0-9_.-]+$/, 'Use a repository name.'),
  workflowName: z.string().trim().min(1).max(200),
  environment: z.enum(ENVIRONMENTS),
  isActive: z.boolean(),
});
