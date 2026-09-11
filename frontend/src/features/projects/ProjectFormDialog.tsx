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
  FormControlLabel,
  Switch,
} from '@mui/material';
import { useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { projectSchema } from './schemas';
import { projectsApi } from '../../api/projects';
import { asApiError } from '../../api/axiosClient';
import type { Project, ProjectInput } from '../../types/resources';
import { useToast } from '../../components/common/ToastProvider';
export function ProjectFormDialog({
  project,
  onClose,
  onSaved,
}: {
  project?: Project;
  onClose: () => void;
  onSaved?: (id: string) => void;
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
  } = useForm<ProjectInput>({
    resolver: zodResolver(projectSchema),
    defaultValues: {
      name: project?.name || '',
      description: project?.description || '',
      repositoryUrl: project?.repositoryUrl || '',
      isActive: project?.isActive ?? true,
    },
  });
  return (
    <Dialog
      open
      onClose={isSubmitting ? undefined : onClose}
      fullWidth
      maxWidth="sm"
      aria-labelledby="project-form-title"
    >
      <form
        noValidate
        onSubmit={handleSubmit(async (data) => {
          try {
            const result = project
              ? await projectsApi.update(project.id, data)
              : await projectsApi.create(data);
            await query.invalidateQueries();
            toast(project ? 'Project updated.' : 'Project created.');
            onClose();
            onSaved?.(result.id);
          } catch (e) {
            const err = asApiError(e);
            setError(err.message);
            err.fieldErrors?.forEach((f) => {
              if (['name', 'description', 'repositoryUrl'].includes(f.field))
                fieldError(f.field as keyof ProjectInput, { message: f.message });
            });
          }
        })}
      >
        <DialogTitle id="project-form-title">
          {project ? 'Edit project' : 'Create project'}
        </DialogTitle>
        <DialogContent>
          <Stack gap={2} pt={1}>
            {error && <Alert severity="error">{error}</Alert>}
            {(['name', 'description', 'repositoryUrl'] as const).map((key) => (
              <TextField
                key={key}
                label={
                  {
                    name: 'Project name',
                    description: 'Description',
                    repositoryUrl: 'Repository URL (optional)',
                  }[key]
                }
                multiline={key === 'description'}
                minRows={key === 'description' ? 3 : undefined}
                {...register(key)}
                error={!!errors[key]}
                helperText={errors[key]?.message}
              />
            ))}
            <Controller
              name="isActive"
              control={control}
              render={({ field }) => (
                <FormControlLabel
                  label="Project active"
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
            {isSubmitting ? 'Saving…' : 'Save project'}
          </Button>
        </DialogActions>
      </form>
    </Dialog>
  );
}
