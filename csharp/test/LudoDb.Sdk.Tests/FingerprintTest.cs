using LudoDb.Sdk;
using Xunit;

namespace LudoDb.Sdk.Tests;

public class FingerprintTest
{
    [Fact]
    public void MatchesThePublishedSamples()
    {
        Assert.Equal(
            "1c4d1f1226599271537c08d01d374751efeef0e2cccc114299f6e9a623b64c5d",
            Fingerprint.Player(730, 547351, 1788660090L));
        Assert.Equal(
            "f13e80c9db67766443842cbdebd058d507558e97d915bcdb59d0f0cee16e5e8b",
            Fingerprint.Build(730, 0, "public", 20458890L, "", 1787614760L));
    }
}
