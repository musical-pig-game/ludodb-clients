import { describe, expect, it } from "vitest";
import { buildFingerprint, playerFingerprint } from "../src/fingerprint.js";

describe("fingerprints", () => {
  it("matches the samples published with the API", async () => {
    await expect(playerFingerprint(730, 547351, 1788660090)).resolves.toBe(
      "1c4d1f1226599271537c08d01d374751efeef0e2cccc114299f6e9a623b64c5d",
    );
    await expect(
      buildFingerprint({
        appid: 730,
        depot: 0,
        branch: "public",
        buildId: 20458890,
        manifest: "",
        epochSecond: 1787614760,
      }),
    ).resolves.toBe(
      "f13e80c9db67766443842cbdebd058d507558e97d915bcdb59d0f0cee16e5e8b",
    );
  });
});
