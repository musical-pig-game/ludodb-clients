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

/// <summary>A JSON object plus the field names the API page documents for that object.</summary>
public abstract class JsonDoc
{
    private readonly HashSet<string> known;

    /// <summary>Build a wrapper. A null value is stored as JSON null.</summary>
    protected JsonDoc(JsonNode? raw, params string[] known)
    {
        Raw = raw ?? JsonNode.Parse("null")!;
        this.known = new HashSet<string>(known);
    }

    /// <summary>The JSON value this wrapper was built from.</summary>
    public JsonNode Raw { get; }

    /// <summary>The JSON object, or JSON null when the body was not an object.</summary>
    protected JsonNode Node => Raw;

    /// <summary>The value at name, including a key the documented type does not name. Null when absent.</summary>
    public JsonNode? Field(string? name)
    {
        if (name == null || Raw is not JsonObject obj) return null;
        return obj[name];
    }

    /// <summary>Keys present on this object that the documented type does not name.</summary>
    public IReadOnlyDictionary<string, JsonNode?> Missed()
    {
        var extra = new Dictionary<string, JsonNode?>();
        if (Raw is not JsonObject obj) return extra;
        foreach (var entry in obj)
        {
            if (!known.Contains(entry.Key)) extra[entry.Key] = entry.Value;
        }
        return extra;
    }

    /// <summary>X-Content-SHA256 for this response, or null when the endpoint did not send it.</summary>
    public string? Sha { get; internal set; }
}
