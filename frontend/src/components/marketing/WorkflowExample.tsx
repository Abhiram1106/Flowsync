import { Alert, Box, Stack, Typography } from '@mui/material';
import { MONO } from '../../config/constants';
export function WorkflowExample() {
  return (
    <Stack gap={2}>
      <Typography>
        Set your repository webhook to the URL shown in Pipeline details. Choose JSON and workflow
        runs, then save the one-time webhook secret in GitHub.
      </Typography>
      <Alert severity="info">
        This workflow produces real workflow_run events when installed in a repository with that
        webhook configured.
      </Alert>
      <Box
        component="pre"
        sx={{
          p: 3,
          bgcolor: 'background.paper',
          border: '1px solid',
          borderColor: 'divider',
          borderRadius: 2,
          fontFamily: MONO,
          whiteSpace: 'pre-wrap',
          overflowWrap: 'anywhere',
        }}
      >
        {
          'name: FlowSync connectivity check\non: [push, workflow_dispatch]\njobs:\n  verify:\n    runs-on: ubuntu-latest\n    steps:\n      - name: Verify runner\n        run: node --version'
        }
      </Box>
    </Stack>
  );
}
