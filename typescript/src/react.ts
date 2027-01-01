import { useCallback, useEffect, useState } from "react";

export interface LudoQuery<T> {
  data: T | null;
  error: Error | null;
  loading: boolean;
  reload: () => void;
}

/**
 * Run a LudoDB call from a React component.
 * Pass a stable `load` (wrap it in `useCallback`) and list the values it closes over in `deps`.
 * The request is ignored after the component unmounts. This hook does not cancel the HTTP call.
 */
export function useLudoQuery<T>(
  load: () => Promise<T>,
  deps: readonly unknown[] = [],
): LudoQuery<T> {
  const [state, setState] = useState<{
    data: T | null;
    error: Error | null;
    loading: boolean;
  }>({
    data: null,
    error: null,
    loading: true,
  });
  const [generation, setGeneration] = useState(0);

  useEffect(() => {
    let live = true;
    setState((current) => ({ data: current.data, error: null, loading: true }));
    load().then(
      (data) => {
        if (!live) return;
        setState({ data, error: null, loading: false });
      },
      (reason: unknown) => {
        if (!live) return;
        const error =
          reason instanceof Error ? reason : new Error(String(reason));
        setState({ data: null, error, loading: false });
      },
    );
    return () => {
      live = false;
    };
    // Callers keep `load` stable and list closed-over values in deps.
  }, [generation, load, ...deps]);

  const reload = useCallback(() => {
    setGeneration((value) => value + 1);
  }, []);

  return {
    data: state.data,
    error: state.error,
    loading: state.loading,
    reload,
  };
}
