import { useForm, Controller } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import {
  Alert,
  Button,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Stack,
  TextField,
  MenuItem,
  FormControlLabel,
  Switch,
} from '@mui/material';
import { useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { pipelineSchema } from './schemas';
import { pipelinesApi } from '../../api/pipelines';
import { asApiError } from '../../api/axiosClient';
import type { Pipeline, PipelineInput, Credentials } from '../../types/resources';
import { ENVIRONMENTS } from '../../config/constants';
import { useToast } from '../../components/common/ToastProvider';
export function PipelineFormDialog({
  pipeline,
  projectId,
  onClose,
  onCreated,
}: {
  pipeline?: Pipeline;
  projectId: string;
  onClose: () => void;
  onCreated?: (credentials: Credentials) => void;
}) {
  const query = useQueryClient();
  const toast = useToast();
  const [error, setError] = useState('');
  const {
    register,
    control,
    handleSubmit,
    setError: fieldError,
    formState: { errors, isSubmitting },
  } = useForm<PipelineInput>({
    resolver: zodResolver(pipelineSchema),
    defaultValues: {
      name: pipeline?.name || '',
      provider: 'GITHUB_ACTIONS',
      repositoryOwner: pipeline?.repositoryOwner || '',
      repositoryName: pipeline?.repositoryName || '',
      workflowName: pipeline?.workflowName || '',
      environment: pipeline?.environment || 'DEVELOPMENT',
      isActive: pipeline?.isActive ?? true,
    },
  });
  return (
    <Dialog
      open
      onClose={isSubmitting ? undefined : onClose}
      fullWidth
      maxWidth="sm"
      aria-labelledby="pipeline-form-title"
    >
      <form
        noValidate
        onSubmit={handleSubmit(async (data) => {
          try {
            if (pipeline) await pipelinesApi.update(pipeline.id, data);
            else {
              const result = await pipelinesApi.create(projectId, data);
              onCreated?.({ webhookSecret: result.webhookSecret, ingestToken: result.ingestToken });
            }
            await query.invalidateQueries();
            toast(pipeline ? 'Pipeline updated.' : 'Pipeline registered.');
            onClose();
          } catch (e) {
            const err = asApiError(e);
            setError(err.message);
            err.fieldErrors?.forEach((f) => {
              if (
                [
                  'name',
                  'repositoryOwner',
                  'repositoryName',
                  'workflowName',
                  'environment',
                ].includes(f.field)
              )
                fieldError(f.field as keyof PipelineInput, { message: f.message });
            });
          }
        })}
      >
        <DialogTitle id="pipeline-form-title">
          {pipeline ? 'Edit pipeline' : 'Register pipeline'}
        </DialogTitle>
        <DialogContent>
          <Stack gap={2} pt={1}>
            {error && <Alert severity="error">{error}</Alert>}
            <TextField label="Provider" value="GitHub Actions" InputProps={{ readOnly: true }} />
            {(['name', 'repositoryOwner', 'repositoryName', 'workflowName'] as const).map((key) => (
              <TextField
                key={key}
                label={
                  {
                    name: 'Pipeline name',
                    repositoryOwner: 'Repository owner',
                    repositoryName: 'Repository name',
                    workflowName: 'Workflow name or file path',
                  }[key]
                }
                {...register(key)}
                error={!!errors[key]}
                helperText={errors[key]?.message}
              />
            ))}
            <Controller
              name="environment"
              control={control}
              render={({ field }) => (
                <TextField select label="Environment" {...field}>
                  {ENVIRONMENTS.map((e) => (
                    <MenuItem value={e} key={e}>
                      {e.toLowerCase()}
                    </MenuItem>
                  ))}
                </TextField>
              )}
            />
            <Controller
              name="isActive"
              control={control}
              render={({ field }) => (
                <FormControlLabel
                  label="Pipeline active"
                  control={<Switch checked={field.value} onChange={(_, v) => field.onChange(v)} />}
                />
              )}
            />
          </Stack>
        </DialogContent>
        <DialogActions>
          <Button disabled={isSubmitting} onClick={onClose}>
            Cancel
          </Button>
          <Button disabled={isSubmitting} type="submit" variant="contained">
            {isSubmitting ? 'Saving…' : 'Save pipeline'}
          </Button>
        </DialogActions>
      </form>
    </Dialog>
  );
}
