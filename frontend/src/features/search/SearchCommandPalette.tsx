import { useHotkeys } from '../../hooks/useHotkeys';
import { usePaletteStore } from '../../store/paletteStore';
import { GlobalSearchDialog } from './GlobalSearchDialog';
export function SearchCommandPalette() {
  const { open, setOpen } = usePaletteStore();
  useHotkeys(() => setOpen(true));
  return <GlobalSearchDialog open={open} onClose={() => setOpen(false)} />;
}
