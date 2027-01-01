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

/// <summary>A JSON array of documented objects. Non-objects in the array are skipped.</summary>
public sealed class DocList<T> where T : JsonDoc
{
    private readonly List<T> items;

    private DocList(JsonNode? raw, List<T> items)
    {
        Raw = raw ?? new JsonArray();
        this.items = items;
    }

    /// <summary>The JSON value this list was built from.</summary>
    public JsonNode Raw { get; }

    /// <summary>Documented objects. Non-objects in the array are skipped.</summary>
    public IReadOnlyList<T> Items => items;

    /// <summary>How many documented objects were kept.</summary>
    public int Size => items.Count;

    /// <summary>The documented object at index.</summary>
    public T this[int index] => items[index];

    /// <summary>X-Content-SHA256 for this response, or null when the endpoint did not send it.</summary>
    public string? Sha { get; internal set; }

    /// <summary>Wrap a JSON array. A non-array becomes an empty list and keeps the original value on <see cref="Raw"/>.</summary>
    public static DocList<T> Of(JsonNode? raw, Func<JsonNode, T> map)
    {
        var items = new List<T>();
        if (raw is JsonArray array)
        {
            foreach (var item in array)
            {
                if (item is JsonObject obj) items.Add(map(obj));
            }
        }
        return new DocList<T>(raw, items);
    }
}
