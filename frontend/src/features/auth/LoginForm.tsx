import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Alert, Button, IconButton, InputAdornment, Stack, TextField } from '@mui/material';
import { Visibility, VisibilityOff } from '@mui/icons-material';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { loginSchema } from './schemas';
import { authApi } from '../../api/auth';
import { asApiError } from '../../api/axiosClient';
import { useAuthStore } from '../../store/authStore';
import { safeNext } from '../../utils/safeNavigation';
import type { LoginInput } from '../../types/auth';
export function LoginForm() {
  const [show, setShow] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginInput>({ resolver: zodResolver(loginSchema) });
  return (
    <Stack
      component="form"
      noValidate
      gap={2}
      onSubmit={handleSubmit(async (data) => {
        setError('');
        try {
          const session = await authApi.login(data);
          useAuthStore.getState().setSession(session);
          navigate(safeNext(params.get('next')), { replace: true });
        } catch (e) {
          setError(
            asApiError(e).status === 401 ? 'Invalid email or password.' : asApiError(e).message,
          );
        }
      })}
    >
      {error && <Alert severity="error">{error}</Alert>}
      <TextField
        label="Email"
        type="email"
        autoComplete="email"
        {...register('email')}
        error={!!errors.email}
        helperText={errors.email?.message}
      />
      <TextField
        label="Password"
        type={show ? 'text' : 'password'}
        autoComplete="current-password"
        {...register('password')}
        error={!!errors.password}
        helperText={errors.password?.message}
        InputProps={{
          endAdornment: (
            <InputAdornment position="end">
              <IconButton
                aria-label={show ? 'Hide password' : 'Show password'}
                onClick={() => setShow(!show)}
                edge="end"
              >
                {show ? <VisibilityOff /> : <Visibility />}
              </IconButton>
            </InputAdornment>
          ),
        }}
      />
      <Button type="submit" variant="contained" disabled={isSubmitting}>
        {isSubmitting ? 'Signing in…' : 'Sign in'}
      </Button>
      <Button
        component={Link}
        to={
          '/register' +
          (params.get('next') ? '?next=' + encodeURIComponent(safeNext(params.get('next'))) : '')
        }
      >
        Create an account
      </Button>
    </Stack>
  );
}
