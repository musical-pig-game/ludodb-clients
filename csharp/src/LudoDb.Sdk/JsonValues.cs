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

using System.Text.Json.Nodes;

namespace LudoDb.Sdk;

internal static class JsonValues
{
    internal static string? Text(JsonNode? raw, string name)
    {
        var value = Child(raw, name);
        return value is JsonValue text && text.TryGetValue<string>(out var word) ? word : null;
    }

    internal static bool? Bool(JsonNode? raw, string name)
    {
        var value = Child(raw, name);
        return value is JsonValue bit && bit.TryGetValue<bool>(out var flag) ? flag : null;
    }

    internal static long? Lng(JsonNode? raw, string name)
    {
        var value = Child(raw, name);
        return value is JsonValue number && Integral(number, out var whole) ? whole : null;
    }

    internal static double? Dbl(JsonNode? raw, string name)
    {
        var value = Child(raw, name);
        if (value is not JsonValue number) return null;
        return number.TryGetValue<double>(out var wide) ? wide : null;
    }

    internal static IReadOnlyList<string> Strings(JsonNode? raw, string name)
    {
        var items = new List<string>();
        if (Child(raw, name) is not JsonArray array) return items;
        foreach (var item in array)
        {
            if (item is JsonValue text && text.TryGetValue<string>(out var word)) items.Add(word);
        }
        return items;
    }

    internal static IReadOnlyList<long> Longs(JsonNode? raw, string name)
    {
        var items = new List<long>();
        if (Child(raw, name) is not JsonArray array) return items;
        foreach (var item in array)
        {
            if (item is JsonValue number && Integral(number, out var whole)) items.Add(whole);
        }
        return items;
    }

    internal static IReadOnlyList<JsonNode> Unknown(JsonNode? raw, string name)
    {
        var items = new List<JsonNode>();
        if (Child(raw, name) is not JsonArray array) return items;
        foreach (var item in array)
        {
            if (item != null) items.Add(item);
        }
        return items;
    }

    internal static T? Obj<T>(JsonNode? raw, string name, Func<JsonNode, T> map) where T : class
    {
        return Child(raw, name) is JsonObject obj ? map(obj) : null;
    }

    internal static IReadOnlyList<T> Objects<T>(JsonNode? raw, string name, Func<JsonNode, T> map)
    {
        var items = new List<T>();
        if (Child(raw, name) is not JsonArray array) return items;
        foreach (var item in array)
        {
            if (item is JsonObject obj) items.Add(map(obj));
        }
        return items;
    }

    private static bool Integral(JsonValue number, out long whole)
    {
        return long.TryParse(number.ToJsonString(), out whole);
    }

    private static JsonNode? Child(JsonNode? raw, string name)
    {
        return raw is JsonObject obj ? obj[name] : null;
    }
}
