import {
  Box,
  Card,
  CardContent,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  Typography,
  Pagination,
  Stack,
} from '@mui/material';
import type { ReactNode } from 'react';
import type { Page } from '../../types/api';
export interface Column<T> {
  label: string;
  render: (row: T) => ReactNode;
}
export function ResponsiveDataTable<T>({
  rows,
  columns,
  rowKey,
  caption,
}: {
  rows: T[];
  columns: Column<T>[];
  rowKey: (row: T) => string;
  caption: string;
}) {
  return (
    <>
      <Box
        sx={{
          display: { xs: 'none', md: 'block' },
          border: '1px solid',
          borderColor: 'divider',
          borderRadius: 2,
          overflow: 'hidden',
        }}
      >
        <Table size="small" sx={{ tableLayout: 'fixed', td: { overflowWrap: 'anywhere' } }}>
          <caption style={{ captionSide: 'top', padding: 16, textAlign: 'left' }}>
            {caption}
          </caption>
          <TableHead>
            <TableRow>
              {columns.map((c) => (
                <TableCell key={c.label} scope="col">
                  {c.label}
                </TableCell>
              ))}
            </TableRow>
          </TableHead>
          <TableBody>
            {rows.map((row) => (
              <TableRow key={rowKey(row)} hover>
                {columns.map((c) => (
                  <TableCell key={c.label}>{c.render(row)}</TableCell>
                ))}
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </Box>
      <Stack sx={{ display: { xs: 'flex', md: 'none' } }} gap={2} aria-label={caption}>
        {rows.map((row) => (
          <Card key={rowKey(row)}>
            <CardContent>
              {columns.map((c) => (
                <Box key={c.label} mb={1.5} sx={{ overflowWrap: 'anywhere' }}>
                  <Typography variant="caption" color="text.secondary" component="div">
                    {c.label}
                  </Typography>
                  {c.render(row)}
                </Box>
              ))}
            </CardContent>
          </Card>
        ))}
      </Stack>
    </>
  );
}
export function PageControls({
  data,
  onPage,
}: {
  data: Pick<Page<unknown>, 'page' | 'totalPages' | 'totalElements'> | undefined;
  onPage: (page: number) => void;
}) {
  if (!data) return null;
  return (
    <Stack
      mt={2}
      gap={2}
      direction={{ xs: 'column', sm: 'row' }}
      justifyContent="space-between"
      alignItems="center"
    >
      <Typography variant="body2" color="text.secondary">
        {data.totalElements} results
      </Typography>
      {data.totalPages > 1 && (
        <Pagination
          count={data.totalPages}
          page={data.page + 1}
          onChange={(_, page) => onPage(page - 1)}
          size="small"
          siblingCount={0}
        />
      )}
    </Stack>
  );
}
