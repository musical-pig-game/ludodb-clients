/**
 * SHA-256 hex of the UTF-8 string `appid:players:epochSecond`.
 * Same function the API documents for player-sample fingerprints.
 */
export async function playerFingerprint(
  appid: number,
  players: number,
  epochSecond: number,
): Promise<string> {
  return sha256Hex(`${appid}:${players}:${epochSecond}`);
}

/**
 * SHA-256 hex of the UTF-8 string `appid:depot:branch:buildId:manifest:epochSecond`.
 * `manifest` may be empty. Same function the API documents for build fingerprints.
 */
export async function buildFingerprint(input: {
  appid: number;
  depot: number;
  branch: string;
  buildId: number;
  manifest: string;
  epochSecond: number;
}): Promise<string> {
  return sha256Hex(
    `${input.appid}:${input.depot}:${input.branch}:${input.buildId}:${input.manifest}:${input.epochSecond}`,
  );
}

async function sha256Hex(text: string): Promise<string> {
  const digest = await crypto.subtle.digest(
    "SHA-256",
    new TextEncoder().encode(text),
  );
  return [...new Uint8Array(digest)]
    .map((byte) => byte.toString(16).padStart(2, "0"))
    .join("");
}
