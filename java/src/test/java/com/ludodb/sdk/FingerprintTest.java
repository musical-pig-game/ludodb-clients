package com.ludodb.sdk;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FingerprintTest {
  @Test
  void matchesThePublishedSamples() {
    new Fingerprint();
    assertEquals(
        "1c4d1f1226599271537c08d01d374751efeef0e2cccc114299f6e9a623b64c5d",
        Fingerprint.player(730, 547351, 1788660090L));
    assertEquals(
        "f13e80c9db67766443842cbdebd058d507558e97d915bcdb59d0f0cee16e5e8b",
        Fingerprint.build(730, 0, "public", 20458890L, "", 1787614760L));
  }
}
