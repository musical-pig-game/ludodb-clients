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

using System.Globalization;
using System.Text;
using System.Text.RegularExpressions;

namespace LudoDb.Sdk;

static class Checks
{
    internal const string DefaultBaseUrl = "https://api.ludodb.com";
    internal const string Disclaimer =
        "LudoDB is an independent data catalog. It is not affiliated with, sponsored by, "
        + "or endorsed by Valve Corporation, or any game developer, publisher, or rightsholder. "
        + "Operator: Musical Pig LLC.";

    private static readonly Regex Day = new(@"^(\d{4})-(\d{2})-(\d{2})$", RegexOptions.CultureInvariant);
    private static readonly Regex Unix = new(@"^\d+$", RegexOptions.CultureInvariant);
    private static readonly Regex Hex = new("^[0-9a-fA-F]{64}$", RegexOptions.CultureInvariant);
    private static readonly Regex TicketPattern = new("^[A-Za-z0-9_-]{1,128}$", RegexOptions.CultureInvariant);
    private static readonly Regex Placeholder = new(@"\{([^}]+)\}", RegexOptions.CultureInvariant);

    internal static long AppId(object? value, string label)
    {
        long number = value switch
        {
            int integer => integer,
            long whole => whole,
            _ => throw new LudoDbValidationException(label + " must be a non-negative integer"),
        };
        if (number < 0) throw new LudoDbValidationException(label + " must be a non-negative integer");
        return number;
    }

    internal static string? Token(object? value)
    {
        if (value == null) return null;
        if (value is not string text) throw new LudoDbValidationException("expected a string");
        text = text.Trim();
        return text.Length == 0 ? null : text;
    }

    internal static string? Flag(bool? value)
    {
        return value == true ? "1" : null;
    }

    internal static string? OptionalQuery(object? value)
    {
        var text = Token(value);
        if (text == null) return null;
        if (new StringInfo(text).LengthInTextElements > 80)
            throw new LudoDbValidationException("q is at most 80 characters");
        return text;
    }

    internal static Dictionary<string, object?> Window(object? start, object? end)
    {
        if (start == null && end == null) return new Dictionary<string, object?>();
        var left = RenderBound("from", start);
        var right = RenderBound("to", end);
        if (left == null || right == null)
            throw new LudoDbValidationException("from and to must be set together");
        return new Dictionary<string, object?> { ["from"] = left, ["to"] = right };
    }

    internal static string? RenderBound(string name, object? value)
    {
        if (value == null) return null;
        if (value is string text)
        {
            text = text.Trim();
            if (text.Length == 0) return null;
            Bound(name, text);
            return text;
        }
        if (value is int number) return EpochText(name, number);
        if (value is long whole) return EpochText(name, whole);
        if (value is DateOnly day) return day.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture);
        if (value is DateTime when) return EpochText(name, AsUnix(when));
        if (value is DateTimeOffset offset) return EpochText(name, offset.ToUnixTimeSeconds());
        throw new LudoDbValidationException(name + " must be unix seconds, YYYY-MM-DD, or a date");
    }

    internal static long Epoch(object? value)
    {
        if (value is int or long) return AppId(value, "epochSecond");
        if (value is DateTime when) return AppId(AsUnix(when), "epochSecond");
        if (value is DateTimeOffset offset) return AppId(offset.ToUnixTimeSeconds(), "epochSecond");
        throw new LudoDbValidationException("epochSecond must be a non-negative integer or a date");
    }

    private static string EpochText(string name, long seconds)
    {
        if (seconds < 0)
            throw new LudoDbValidationException(name + " must be unix seconds or YYYY-MM-DD");
        return seconds.ToString(CultureInfo.InvariantCulture);
    }

    private static long AsUnix(DateTime when)
    {
        DateTime utc;
        if (when.Kind == DateTimeKind.Local) utc = when.ToUniversalTime();
        else if (when.Kind == DateTimeKind.Unspecified) utc = DateTime.SpecifyKind(when, DateTimeKind.Utc);
        else utc = when;
        return new DateTimeOffset(utc).ToUnixTimeSeconds();
    }

    internal static string Name(object? value)
    {
        var text = Token(value);
        if (text == null) throw new LudoDbValidationException("name is required");
        return text;
    }

    internal static string Ticket(object? value)
    {
        if (value is not string text || !TicketPattern.IsMatch(text))
            throw new LudoDbValidationException("ticket must be 1-128 letters, digits, underscore, or hyphen");
        return text;
    }

    internal static string Ids(IReadOnlyList<object>? ids)
    {
        if (ids == null || ids.Count == 0 || ids.Count > 20)
            throw new LudoDbValidationException("ids must contain 1 to 20 app ids");
        var parts = new List<string>(ids.Count);
        foreach (var id in ids) parts.Add(AppId(id, "id").ToString(CultureInfo.InvariantCulture));
        return string.Join(",", parts);
    }

    internal static List<object> PlayerItems(IReadOnlyList<PlayerSample?>? items)
    {
        var output = new List<object>();
        foreach (var item in Limited(items))
        {
            if (item == null) throw new LudoDbValidationException("verify item must be a PlayerSample");
            output.Add(item.Wire());
        }
        return output;
    }

    internal static List<object> BuildItems(IReadOnlyList<BuildSample?>? items)
    {
        var output = new List<object>();
        foreach (var item in Limited(items))
        {
            if (item == null) throw new LudoDbValidationException("verify item must be a BuildSample");
            output.Add(item.Wire());
        }
        return output;
    }

    internal static string FillPath(string template, IReadOnlyDictionary<string, object?>? parameters)
    {
        var matcher = Placeholder.Match(template);
        var index = 0;
        var builder = new StringBuilder();
        while (matcher.Success)
        {
            builder.Append(template, index, matcher.Index - index);
            var key = matcher.Groups[1].Value;
            object? value = null;
            var found = parameters != null && parameters.TryGetValue(key, out value);
            if (!found || value == null)
                throw new LudoDbValidationException("missing path parameter " + key);
            builder.Append(Uri.EscapeDataString(string.Format(CultureInfo.InvariantCulture, "{0}", value)));
            index = matcher.Index + matcher.Length;
            matcher = matcher.NextMatch();
        }
        builder.Append(template, index, template.Length - index);
        return builder.ToString();
    }

    internal static string Query(IReadOnlyDictionary<string, object?>? parameters)
    {
        if (parameters == null || parameters.Count == 0) return "";
        var parts = new List<string>();
        foreach (var pair in parameters)
        {
            if (pair.Value == null || (pair.Value is string text && text.Length == 0)) continue;
            string rendered = pair.Value switch
            {
                string textValue => textValue,
                IFormattable formattable => formattable.ToString(null, CultureInfo.InvariantCulture)!,
                _ => pair.Value.ToString()!,
            };
            parts.Add(Uri.EscapeDataString(pair.Key) + "=" + Uri.EscapeDataString(rendered));
        }
        return parts.Count == 0 ? "" : "?" + string.Join("&", parts);
    }

    internal static string Base(string value)
    {
        if (!Uri.TryCreate(value, UriKind.Absolute, out var uri))
            throw new LudoDbValidationException("baseUrl is not a valid URL");
        if (uri.Scheme != Uri.UriSchemeHttp && uri.Scheme != Uri.UriSchemeHttps)
            throw new LudoDbValidationException("baseUrl must be http or https");
        if (uri.UserInfo.Length > 0)
            throw new LudoDbValidationException("baseUrl must not include credentials");
        var text = uri.GetComponents(UriComponents.SchemeAndServer | UriComponents.Path, UriFormat.UriEscaped);
        while (text.EndsWith('/')) text = text[..^1];
        return text;
    }

    internal static long? HeaderInt(IReadOnlyDictionary<string, string>? headers, string name)
    {
        if (headers == null) return null;
        string? raw = null;
        foreach (var pair in headers)
        {
            if (pair.Key.Equals(name, StringComparison.OrdinalIgnoreCase)) raw = pair.Value;
        }
        if (raw == null || raw.Trim().Length == 0) return null;
        var text = raw.Trim();
        foreach (var ch in text)
        {
            if (!char.IsDigit(ch)) return null;
        }
        if (!long.TryParse(text, NumberStyles.None, CultureInfo.InvariantCulture, out var value)) return null;
        if (value > 9007199254740991L) return null;
        return value;
    }

    internal static string? ContentSha(IReadOnlyDictionary<string, string>? headers)
    {
        if (headers == null) return null;
        string? raw = null;
        foreach (var pair in headers)
        {
            if (pair.Key.Equals("x-content-sha256", StringComparison.OrdinalIgnoreCase)) raw = pair.Value;
        }
        if (raw == null) return null;
        var text = raw.Trim().ToLowerInvariant();
        return Hex.IsMatch(text) ? text : null;
    }

    private static void Bound(string name, string value)
    {
        if (Day.IsMatch(value))
        {
            if (!DateOnly.TryParseExact(value, "yyyy-MM-dd", CultureInfo.InvariantCulture, DateTimeStyles.None, out _))
                throw new LudoDbValidationException(name + " is not a real UTC date");
            return;
        }
        if (Unix.IsMatch(value)) return;
        throw new LudoDbValidationException(name + " must be unix seconds or YYYY-MM-DD");
    }

    private static IReadOnlyList<T?> Limited<T>(IReadOnlyList<T?>? items)
    {
        if (items == null || items.Count == 0 || items.Count > 100)
            throw new LudoDbValidationException("items must contain 1 to 100 entries");
        return items;
    }

    internal static string FingerprintHex(string value)
    {
        if (!Hex.IsMatch(value)) throw new LudoDbValidationException("fingerprint must be 64 hex characters");
        return value.ToLowerInvariant();
    }
}
