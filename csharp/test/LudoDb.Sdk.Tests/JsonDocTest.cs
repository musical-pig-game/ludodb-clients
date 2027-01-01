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
using Xunit;

namespace LudoDb.Sdk.Tests;

public class JsonDocTest
{
    [Fact]
    public void ReadsADocumentedFieldAndKeepsTheRest()
    {
        var health = new Health(JsonNode.Parse("{\"ok\":true,\"region\":\"us\",\"name\":null}"));
        Assert.Equal(true, health.Ok);
        Assert.Null(health.Name);
        Assert.Null(health.Field("absent"));
        Assert.Equal("us", health.Field("region")!.GetValue<string>());
        Assert.Equal("us", health.Missed()["region"]!.GetValue<string>());
        Assert.False(health.Missed().ContainsKey("ok"));
        Assert.Null(new Health(null).Field("ok"));
        Assert.Empty(new Health(JsonNode.Parse("null")).Missed());
        Assert.Null(health.Field(null));
        Assert.NotNull(health.Raw);
    }

    [Fact]
    public void WrongTypesAreNullAndListsSkipNonObjects()
    {
        var raw = JsonNode.Parse("{\"name\":1,\"ok\":\"yes\",\"titles\":1.5,\"share\":3,\"note\":null}")!;
        Assert.Null(JsonValues.Text(raw, "missing"));
        Assert.Null(JsonValues.Text(raw, "name"));
        Assert.Null(JsonValues.Text(raw, "note"));
        Assert.Equal("s", JsonValues.Text(JsonNode.Parse("{\"name\":\"s\"}"), "name"));
        Assert.Null(JsonValues.Text(null, "name"));
        Assert.Null(JsonValues.Text(JsonNode.Parse("[]"), "name"));
        Assert.Null(JsonValues.Bool(raw, "missing"));
        Assert.Null(JsonValues.Bool(raw, "ok"));
        Assert.Null(JsonValues.Bool(raw, "note"));
        Assert.Equal(false, JsonValues.Bool(JsonNode.Parse("{\"ok\":false}"), "ok"));
        Assert.Null(JsonValues.Lng(raw, "missing"));
        Assert.Null(JsonValues.Lng(raw, "titles"));
        Assert.Null(JsonValues.Lng(raw, "note"));
        Assert.Null(JsonValues.Lng(raw, "ok"));
        Assert.Equal(3L, JsonValues.Lng(JsonNode.Parse("{\"titles\":3}"), "titles"));
        Assert.Null(JsonValues.Dbl(raw, "missing"));
        Assert.Null(JsonValues.Dbl(raw, "note"));
        Assert.Null(JsonValues.Dbl(raw, "ok"));
        Assert.Equal(1.5, JsonValues.Dbl(raw, "titles"));
        Assert.Equal(3d, JsonValues.Dbl(raw, "share"));
        Assert.Empty(JsonValues.Strings(raw, "missing"));
        Assert.Empty(JsonValues.Strings(raw, "name"));
        Assert.Equal(new[] { "s" }, JsonValues.Strings(JsonNode.Parse("{\"tags\":[\"s\",1]}"), "tags"));
        Assert.Empty(JsonValues.Longs(raw, "missing"));
        Assert.Empty(JsonValues.Longs(raw, "name"));
        Assert.Equal(new[] { 3L }, JsonValues.Longs(JsonNode.Parse("{\"n\":[3,1.5,\"s\"]}"), "n"));
        Assert.Empty(JsonValues.Unknown(raw, "missing"));
        Assert.Empty(JsonValues.Unknown(raw, "name"));
        Assert.Equal(2, JsonValues.Unknown(JsonNode.Parse("{\"n\":[1,\"s\",null]}"), "n").Count);
        Assert.Null(JsonValues.Obj(raw, "missing", node => new Health(node)));
        Assert.Null(JsonValues.Obj(raw, "name", node => new Health(node)));
        Assert.Equal(true, JsonValues.Obj(JsonNode.Parse("{\"steam\":{\"exhausted\":true}}"), "steam", node => new SteamFlag(node))!.Exhausted);
        Assert.Empty(JsonValues.Objects(raw, "missing", node => new PulseCard(node)));
        Assert.Empty(JsonValues.Objects(raw, "name", node => new PulseCard(node)));
        Assert.Single(JsonValues.Objects(JsonNode.Parse("{\"rows\":[1,{\"appid\":3,\"name\":\"s\",\"currentPlayers\":3}]}"), "rows", node => new PulseCard(node)));

        var mixed = DocList<AppCard>.Of(JsonNode.Parse("[1,{\"appid\":3}]"), node => new AppCard(node));
        Assert.Equal(1, mixed.Size);
        Assert.Equal(3L, mixed[0].Appid);
        Assert.Single(mixed.Items);
        Assert.True(mixed.Raw is JsonArray);
        var empty = DocList<AppCard>.Of(null, node => new AppCard(node));
        Assert.Equal(0, empty.Size);
        Assert.Empty(DocList<AppCard>.Of(JsonNode.Parse("{\"a\":1}"), node => new AppCard(node)).Items);
    }
}
