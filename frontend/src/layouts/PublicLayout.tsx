import { Box, Button, Container, Stack, Typography, Tooltip } from '@mui/material';
import { Link, Outlet } from 'react-router-dom';
import { env } from '../config/env';
export default function PublicLayout() {
  return (
    <>
      <Box component="header" sx={{ borderBottom: '1px solid', borderColor: 'divider' }}>
        <Container>
          <Stack
            component="nav"
            aria-label="Public navigation"
            direction="row"
            alignItems="center"
            gap={1}
            flexWrap="wrap"
            py={2}
          >
            <Typography
              component={Link}
              to="/"
              variant="h3"
              color="text.primary"
              sx={{ textDecoration: 'none', mr: 'auto' }}
            >
              FlowSync<span style={{ color: '#85b7ff' }}> /</span>
            </Typography>
            <Button component={Link} to="/features">
              Features
            </Button>
            <Button component={Link} to="/documentation">
              Docs
            </Button>
            {env.repositoryUrl ? (
              <Button href={env.repositoryUrl} target="_blank" rel="noopener noreferrer">
                GitHub
              </Button>
            ) : (
              <Tooltip title="The operator has not configured a source repository link.">
                <span>
                  <Button disabled>GitHub</Button>
                </span>
              </Tooltip>
            )}
            <Button component={Link} to="/login">
              Sign in
            </Button>
            <Button component={Link} to="/register" variant="contained">
              Get started
            </Button>
          </Stack>
        </Container>
      </Box>
      <Box component="main">
        <Outlet />
      </Box>
      <Container component="footer" sx={{ py: 5, borderTop: '1px solid', borderColor: 'divider' }}>
        <Stack direction="row" gap={3} flexWrap="wrap">
          <Typography color="text.secondary">FlowSync · CI/CD observability</Typography>
          <Button component={Link} to="/documentation">
            Documentation & security
          </Button>
          <Button component={Link} to="/features">
            Features
          </Button>
        </Stack>
      </Container>
    </>
  );
}
