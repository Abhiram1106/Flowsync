import { lazy, Suspense, type ReactNode } from 'react';
import { createBrowserRouter } from 'react-router-dom';
import { ProtectedRoute } from './ProtectedRoute';
import { AdminRoute } from './AdminRoute';
import { RouteErrorBoundary } from './RouteErrorBoundary';
import { LoadingSkeleton } from '../components/common/DataStates';
const PublicLayout = lazy(() => import('../layouts/PublicLayout'));
const AppShell = lazy(() => import('../layouts/AppShell'));
const HomePage = lazy(() => import('../pages/public/HomePage'));
const FeaturesPage = lazy(() => import('../pages/public/FeaturesPage'));
const DocumentationPage = lazy(() => import('../pages/public/DocumentationPage'));
const DashboardPage = lazy(() => import('../pages/app/DashboardPage'));
const ProjectsPage = lazy(() => import('../pages/app/ProjectsPage'));
const ProjectDetailPage = lazy(() => import('../pages/app/ProjectDetailPage'));
const PipelinesPage = lazy(() => import('../pages/app/PipelinesPage'));
const PipelineComparePage = lazy(() => import('../pages/app/PipelineComparePage'));
const PipelineDetailPage = lazy(() => import('../pages/app/PipelineDetailPage'));
const RunsPage = lazy(() => import('../pages/app/RunsPage'));
const RunDetailPage = lazy(() => import('../pages/app/RunDetailPage'));
const IncidentsPage = lazy(() => import('../pages/app/IncidentsPage'));
const IncidentDetailPage = lazy(() => import('../pages/app/IncidentDetailPage'));
const EnvironmentsPage = lazy(() => import('../pages/app/EnvironmentsPage'));
const NotificationsPage = lazy(() => import('../pages/app/NotificationsPage'));
const WebhooksPage = lazy(() => import('../pages/app/WebhooksPage'));
const ProfilePage = lazy(() => import('../pages/app/ProfilePage'));
const SettingsPage = lazy(() => import('../pages/app/SettingsPage'));
const AdminPage = lazy(() => import('../pages/admin/AdminPage'));
const AdminUsersPage = lazy(() => import('../pages/admin/AdminUsersPage'));
const AdminAuditLogsPage = lazy(() => import('../pages/admin/AdminAuditLogsPage'));
const AdminSystemHealthPage = lazy(() => import('../pages/admin/AdminSystemHealthPage'));
const LoginPage = lazy(() => import('../pages/auth/LoginPage'));
const RegisterPage = lazy(() => import('../pages/auth/RegisterPage'));
const NotFoundPage = lazy(() => import('../pages/NotFoundPage'));
const wrap = (node: ReactNode) => <Suspense fallback={<LoadingSkeleton />}>{node}</Suspense>;
export const router = createBrowserRouter([
  {
    errorElement: <RouteErrorBoundary />,
    children: [
      {
        element: wrap(<PublicLayout />),
        children: [
          { path: '/', element: wrap(<HomePage />) },
          { path: '/features', element: wrap(<FeaturesPage />) },
          { path: '/documentation', element: wrap(<DocumentationPage />) },
          { path: '/login', element: wrap(<LoginPage />) },
          { path: '/register', element: wrap(<RegisterPage />) },
        ],
      },
      {
        element: <ProtectedRoute />,
        children: [
          {
            element: wrap(<AppShell />),
            children: [
              { path: '/dashboard', element: wrap(<DashboardPage />) },
              { path: '/projects', element: wrap(<ProjectsPage />) },
              { path: '/projects/:projectId', element: wrap(<ProjectDetailPage />) },
              { path: '/pipelines', element: wrap(<PipelinesPage />) },
              { path: '/pipelines/compare', element: wrap(<PipelineComparePage />) },
              { path: '/pipelines/:pipelineId', element: wrap(<PipelineDetailPage />) },
              { path: '/pipelines/:pipelineId/runs', element: wrap(<RunsPage />) },
              { path: '/pipelines/:pipelineId/runs/:runId', element: wrap(<RunDetailPage />) },
              { path: '/runs', element: wrap(<RunsPage />) },
              { path: '/incidents', element: wrap(<IncidentsPage />) },
              { path: '/incidents/:incidentId', element: wrap(<IncidentDetailPage />) },
              { path: '/environments', element: wrap(<EnvironmentsPage />) },
              { path: '/notifications', element: wrap(<NotificationsPage />) },
              { path: '/webhooks', element: wrap(<WebhooksPage />) },
              { path: '/profile', element: wrap(<ProfilePage />) },
              { path: '/settings', element: wrap(<SettingsPage />) },
              {
                element: <AdminRoute />,
                children: [
                  { path: '/admin', element: wrap(<AdminPage />) },
                  { path: '/admin/users', element: wrap(<AdminUsersPage />) },
                  { path: '/admin/audit-logs', element: wrap(<AdminAuditLogsPage />) },
                  { path: '/admin/system-health', element: wrap(<AdminSystemHealthPage />) },
                ],
              },
            ],
          },
        ],
      },
      { path: '*', element: wrap(<NotFoundPage />) },
    ],
  },
]);
