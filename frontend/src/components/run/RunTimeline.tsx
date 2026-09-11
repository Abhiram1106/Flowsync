import { List, ListItem, ListItemText } from '@mui/material';
import type { Run } from '../../types/monitoring';
import { absoluteTime } from '../../utils/formatters';
export function RunTimeline({ run }: { run: Run }) {
  return (
    <List aria-label="Run timing">
      <ListItem>
        <ListItemText
          primary="First received by FlowSync"
          secondary={absoluteTime(run.createdAt)}
        />
      </ListItem>
      <ListItem>
        <ListItemText primary="Provider start time" secondary={absoluteTime(run.startedAt)} />
      </ListItem>
      <ListItem>
        <ListItemText
          primary="Provider completion time"
          secondary={absoluteTime(run.completedAt)}
        />
      </ListItem>
      <ListItem>
        <ListItemText primary="Last persisted update" secondary={absoluteTime(run.updatedAt)} />
      </ListItem>
    </List>
  );
}
