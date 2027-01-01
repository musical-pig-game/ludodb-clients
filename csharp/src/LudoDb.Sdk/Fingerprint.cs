using System.Globalization;
using System.Security.Cryptography;
using System.Text;

namespace LudoDb.Sdk;

/// <summary>SHA-256 fingerprints documented by the public API.</summary>
public static class Fingerprint
{
    /// <summary>SHA-256 hex of the UTF-8 string <c>appid:players:epochSecond</c>.</summary>
    public static string Player(long appid, long players, long epochSecond)
    {
        return Hex(SHA256.HashData(Encoding.UTF8.GetBytes(Format(appid, players, epochSecond))));
    }

    /// <summary>SHA-256 hex of <c>appid:depot:branch:buildId:manifest:epochSecond</c>.</summary>
    public static string Build(long appid, long depot, string branch, long buildId, string manifest, long epochSecond)
    {
        var text = string.Create(
            CultureInfo.InvariantCulture,
            $"{appid}:{depot}:{branch}:{buildId}:{manifest}:{epochSecond}");
        return Hex(SHA256.HashData(Encoding.UTF8.GetBytes(text)));
    }

    private static string Format(long appid, long players, long epochSecond)
    {
        return string.Create(CultureInfo.InvariantCulture, $"{appid}:{players}:{epochSecond}");
    }

    private static string Hex(byte[] digest)
    {
        var chars = new char[digest.Length * 2];
        for (var i = 0; i < digest.Length; i++)
        {
            var piece = digest[i];
            chars[i * 2] = HexDigits[piece >> 4];
            chars[i * 2 + 1] = HexDigits[piece & 0xf];
        }
        return new string(chars);
    }

    private static readonly char[] HexDigits = "0123456789abcdef".ToCharArray();
}
