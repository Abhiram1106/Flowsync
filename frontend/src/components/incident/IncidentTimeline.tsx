import { List, ListItem, ListItemText } from '@mui/material';
import type { Incident } from '../../types/operations';
import { absoluteTime } from '../../utils/formatters';
export function IncidentTimeline({ incident: i }: { incident: Incident }) {
  const entries = [
    { time: i.firstOccurredAt, title: 'Failure streak began' },
    ...(i.acknowledgedAt
      ? [{ time: i.acknowledgedAt, title: 'Acknowledged by ' + i.acknowledgedBy }]
      : []),
    ...i.notes.map((n) => ({ time: n.createdAt, title: n.authorName + ': ' + n.body })),
    ...(i.resolvedAt
      ? [
          {
            time: i.resolvedAt,
            title: i.resolvedAutomatically
              ? 'Automatically resolved by a successful run'
              : 'Manually resolved',
          },
        ]
      : []),
  ].sort((a, b) => a.time.localeCompare(b.time));
  return (
    <List aria-label="Incident timeline">
      {entries.map((e, index) => (
        <ListItem key={index} divider>
          <ListItemText
            primary={e.title}
            secondary={absoluteTime(e.time)}
            sx={{ whiteSpace: 'pre-wrap', overflowWrap: 'anywhere' }}
          />
        </ListItem>
      ))}
    </List>
  );
}
