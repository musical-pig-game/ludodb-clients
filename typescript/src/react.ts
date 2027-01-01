// SPDX-License-Identifier: Apache-2.0
//
// Copyright 2027 Musical Pig LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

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
