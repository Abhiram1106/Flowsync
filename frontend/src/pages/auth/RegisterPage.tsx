import { AuthLayout } from '../../layouts/AuthLayout';
import { RegisterForm } from '../../features/auth/RegisterForm';
export default function RegisterPage() {
  return (
    <AuthLayout title="Create your account">
      <RegisterForm />
    </AuthLayout>
  );
}
