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

namespace LudoDb.Sdk;

/// <summary>
/// One item for <see cref="LudoDb.VerifyIntegrity"/>.
/// <see cref="Fingerprint"/> is a stored hash. <see cref="Of(long, long, long)"/> is the sample.
/// The constructor is private.
/// </summary>
public sealed class PlayerSample
{
    private readonly string? fingerprint;
    private readonly long appid;
    private readonly long players;
    private readonly long epochSecond;
    private readonly bool hash;

    private PlayerSample(string? fingerprint, long appid, long players, long epochSecond, bool hash)
    {
        this.fingerprint = fingerprint;
        this.appid = appid;
        this.players = players;
        this.epochSecond = epochSecond;
        this.hash = hash;
    }

    /// <summary>A stored fingerprint. 64 hex characters.</summary>
    public static PlayerSample Fingerprint(string value)
    {
        return new PlayerSample(Checks.FingerprintHex(value), 0, 0, 0, true);
    }

    /// <summary>App id, player count, and unix seconds.</summary>
    public static PlayerSample Of(long appid, long players, long epochSecond)
    {
        return Of(appid, players, (object)epochSecond);
    }

    /// <summary>App id, player count, and a <see cref="DateTime"/> sent as unix seconds.</summary>
    public static PlayerSample Of(long appid, long players, DateTime when)
    {
        return Of(appid, players, (object)when);
    }

    /// <summary>App id, player count, and a <see cref="DateTimeOffset"/> sent as unix seconds.</summary>
    public static PlayerSample Of(long appid, long players, DateTimeOffset when)
    {
        return Of(appid, players, (object)when);
    }

    private static PlayerSample Of(long appid, long players, object when)
    {
        return new PlayerSample(
            null,
            Checks.AppId(appid, "id"),
            Checks.AppId(players, "players"),
            Checks.Epoch(when),
            false);
    }

    internal object Wire()
    {
        if (hash) return fingerprint!;
        return new Dictionary<string, object>
        {
            ["appid"] = appid,
            ["players"] = players,
            ["epochSecond"] = epochSecond,
        };
    }
}

/// <summary>
/// One item for <see cref="LudoDb.VerifyBuilds"/>.
/// <see cref="Fingerprint"/> is a stored hash. <see cref="Of(long, long, string, long, string, long)"/> is the build.
/// The constructor is private.
/// </summary>
public sealed class BuildSample
{
    private readonly string? fingerprint;
    private readonly long appid;
    private readonly long depot;
    private readonly string? branch;
    private readonly long buildId;
    private readonly string? manifest;
    private readonly long epochSecond;
    private readonly bool hash;

    private BuildSample(
        string? fingerprint,
        long appid,
        long depot,
        string? branch,
        long buildId,
        string? manifest,
        long epochSecond,
        bool hash)
    {
        this.fingerprint = fingerprint;
        this.appid = appid;
        this.depot = depot;
        this.branch = branch;
        this.buildId = buildId;
        this.manifest = manifest;
        this.epochSecond = epochSecond;
        this.hash = hash;
    }

    /// <summary>A stored fingerprint. 64 hex characters.</summary>
    public static BuildSample Fingerprint(string value)
    {
        return new BuildSample(Checks.FingerprintHex(value), 0, 0, null, 0, null, 0, true);
    }

    /// <summary>Stored build fields. <paramref name="manifest"/> may be empty. <paramref name="epochSecond"/> is unix seconds.</summary>
    public static BuildSample Of(long appid, long depot, string branch, long buildId, string manifest, long epochSecond)
    {
        return Of(appid, depot, branch, buildId, manifest, (object)epochSecond);
    }

    /// <summary>Same fields. The <see cref="DateTime"/> is sent as unix seconds.</summary>
    public static BuildSample Of(long appid, long depot, string branch, long buildId, string manifest, DateTime when)
    {
        return Of(appid, depot, branch, buildId, manifest, (object)when);
    }

    /// <summary>Same fields. The <see cref="DateTimeOffset"/> is sent as unix seconds.</summary>
    public static BuildSample Of(long appid, long depot, string branch, long buildId, string manifest, DateTimeOffset when)
    {
        return Of(appid, depot, branch, buildId, manifest, (object)when);
    }

    private static BuildSample Of(long appid, long depot, string? branch, long buildId, string? manifest, object when)
    {
        if (branch == null || manifest == null)
            throw new LudoDbValidationException("branch and manifest must be strings");
        return new BuildSample(
            null,
            Checks.AppId(appid, "id"),
            Checks.AppId(depot, "depot"),
            branch,
            Checks.AppId(buildId, "buildId"),
            manifest,
            Checks.Epoch(when),
            false);
    }

    internal object Wire()
    {
        if (hash) return fingerprint!;
        return new Dictionary<string, object>
        {
            ["appid"] = appid,
            ["depot"] = depot,
            ["branch"] = branch!,
            ["buildId"] = buildId,
            ["manifest"] = manifest!,
            ["epochSecond"] = epochSecond,
        };
    }
}
