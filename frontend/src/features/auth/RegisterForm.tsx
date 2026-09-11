import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { Alert, Button, LinearProgress, Stack, TextField, Typography } from '@mui/material';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { registerSchema } from './schemas';
import { authApi } from '../../api/auth';
import { asApiError } from '../../api/axiosClient';
import { useAuthStore } from '../../store/authStore';
import { safeNext } from '../../utils/safeNavigation';
export function RegisterForm() {
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const {
    register,
    handleSubmit,
    watch,
    formState: { errors, isSubmitting },
  } = useForm<z.infer<typeof registerSchema>>({ resolver: zodResolver(registerSchema) });
  const password = watch('password') || '';
  const strength = Math.min(
    100,
    password.length * 5 + (/[A-Z]/.test(password) ? 10 : 0) + (/[^a-zA-Z]/.test(password) ? 10 : 0),
  );
  return (
    <Stack
      component="form"
      noValidate
      gap={2}
      onSubmit={handleSubmit(async ({ name, email, password }) => {
        setError('');
        try {
          const session = await authApi.register({ name, email, password });
          useAuthStore.getState().setSession(session);
          navigate(safeNext(params.get('next')), { replace: true });
        } catch (e) {
          setError(asApiError(e).message);
        }
      })}
    >
      {error && <Alert severity="error">{error}</Alert>}
      {(['name', 'email', 'password', 'confirmPassword'] as const).map((key) => (
        <TextField
          key={key}
          label={
            {
              name: 'Name',
              email: 'Email',
              password: 'Password',
              confirmPassword: 'Confirm password',
            }[key]
          }
          type={
            key.toLowerCase().includes('password') ? 'password' : key === 'email' ? 'email' : 'text'
          }
          autoComplete={key.toLowerCase().includes('password') ? 'new-password' : key}
          {...register(key)}
          error={!!errors[key]}
          helperText={errors[key]?.message}
        />
      ))}
      <LinearProgress
        variant="determinate"
        value={strength}
        aria-label="Password strength estimate"
      />
      <Typography variant="caption" color="text.secondary">
        Use a unique passphrase of at least 10 characters. Strength estimate:{' '}
        {strength < 50 ? 'short' : strength < 85 ? 'moderate' : 'long'}.
      </Typography>
      <Button type="submit" variant="contained" disabled={isSubmitting}>
        {isSubmitting ? 'Creating account…' : 'Create account'}
      </Button>
      <Button component={Link} to="/login">
        Already registered? Sign in
      </Button>
    </Stack>
  );
}
