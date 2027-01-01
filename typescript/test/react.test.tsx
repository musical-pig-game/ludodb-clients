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

/** @vitest-environment happy-dom */
import { act, render, screen } from "@testing-library/react";
import { useCallback, useState } from "react";
import { describe, expect, it } from "vitest";
import { useLudoQuery } from "../src/react.js";

function deferred<T>() {
  let resolve: (value: T) => void = () => {};
  let reject: (reason: unknown) => void = () => {};
  const promise = new Promise<T>((res, rej) => {
    resolve = res;
    reject = rej;
  });
  return { promise, resolve, reject };
}

describe("useLudoQuery", () => {
  it("loads, reloads, and keeps the last value while the next call is in flight", async () => {
    const first = deferred<number>();
    const second = deferred<number>();
    const loads = [first, second];
    function Probe() {
      const load = useCallback(() => {
        const next = loads.shift();
        return next ? next.promise : Promise.resolve(0);
      }, []);
      const query = useLudoQuery(load, ["static"]);
      return (
        <div>
          <span>{query.loading ? "loading" : "ready"}</span>
          <span>{query.data === null ? "empty" : String(query.data)}</span>
          <span>{query.error?.message ?? ""}</span>
          <button onClick={query.reload}>reload</button>
        </div>
      );
    }
    render(<Probe />);
    expect(screen.getByText("loading")).toBeTruthy();
    await act(async () => {
      first.resolve(4);
    });
    expect(screen.getByText("ready")).toBeTruthy();
    expect(screen.getByText("4")).toBeTruthy();
    await act(async () => {
      screen.getByText("reload").click();
    });
    expect(screen.getByText("loading")).toBeTruthy();
    expect(screen.getByText("4")).toBeTruthy();
    await act(async () => {
      second.resolve(9);
    });
    expect(screen.getByText("9")).toBeTruthy();
  });

  it("reports Error and non-Error failures", async () => {
    function ErrorProbe() {
      const load = useCallback(() => Promise.reject(new Error("down")), []);
      const query = useLudoQuery(load);
      return <span>{query.error ? query.error.message : "none"}</span>;
    }
    function PlainProbe() {
      const load = useCallback(() => Promise.reject("nope"), []);
      const query = useLudoQuery(load, ["dep"]);
      return <span>{query.error ? query.error.message : "none"}</span>;
    }
    const view = render(<ErrorProbe />);
    await act(async () => {
      await Promise.resolve();
    });
    expect(screen.getByText("down")).toBeTruthy();
    view.rerender(<PlainProbe />);
    await act(async () => {
      await Promise.resolve();
    });
    expect(screen.getByText("nope")).toBeTruthy();
  });

  it("ignores a result and a failure after unmount", async () => {
    const ok = deferred<number>();
    const bad = deferred<number>();
    function Leave({ which }: { which: "ok" | "bad" }) {
      const [gone, setGone] = useState(false);
      if (gone) return <span>gone</span>;
      return (
        <div>
          <Child which={which} />
          <button onClick={() => setGone(true)}>leave</button>
        </div>
      );
    }
    function Child({ which }: { which: "ok" | "bad" }) {
      const load = useCallback(
        () => (which === "ok" ? ok.promise : bad.promise),
        [which],
      );
      useLudoQuery(load, [which]);
      return <span>mounted</span>;
    }
    const first = render(<Leave which="ok" />);
    await act(async () => {
      screen.getByText("leave").click();
    });
    await act(async () => {
      ok.resolve(1);
    });
    expect(screen.getByText("gone")).toBeTruthy();
    first.unmount();

    render(<Leave which="bad" />);
    await act(async () => {
      screen.getByText("leave").click();
    });
    await act(async () => {
      bad.reject(new Error("late"));
    });
    expect(screen.getByText("gone")).toBeTruthy();
  });
});
