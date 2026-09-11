import { Button, List, ListItem, ListItemText, Typography } from '@mui/material';
import { Link } from 'react-router-dom';
import type { Activity } from '../../types/operations';
import { resourceLink } from '../../utils/safeNavigation';
import { absoluteTime } from '../../utils/formatters';
export function ActivityTimeline({ entries }: { entries: Activity[] }) {
  if (!entries.length)
    return <Typography color="text.secondary">No recent activity recorded.</Typography>;
  return (
    <List aria-label="Activity timeline">
      {entries.map((entry, i) => (
        <ListItem key={entry.type + entry.timestamp + i} divider alignItems="flex-start">
          <ListItemText
            primary={entry.title}
            secondary={entry.description + ' · ' + absoluteTime(entry.timestamp)}
          />
          <Button
            component={Link}
            to={
              entry.links.deliveryId
                ? '/webhooks?deliveryId=' + entry.links.deliveryId
                : resourceLink(entry.links)
            }
          >
            Inspect
          </Button>
        </ListItem>
      ))}
    </List>
  );
}
