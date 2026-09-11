import { useSearchParams } from 'react-router-dom';
export function useQueryParamFilters() {
  const [params, setParams] = useSearchParams();
  const values = Object.fromEntries(params);
  const page = Math.max(
    0,
    Number.isFinite(Number(values.page)) ? Math.floor(Number(values.page || 0)) : 0,
  );
  return {
    values,
    page,
    set: (name: string, value: string) =>
      setParams((old) => {
        const next = new URLSearchParams(old);
        if (value) next.set(name, value);
        else next.delete(name);
        if (name !== 'page') next.delete('page');
        return next;
      }),
    clear: () => setParams({}),
  };
}
