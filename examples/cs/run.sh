#!/usr/bin/env bash
# Clone the C# client, compile it, and read health plus app 730.
set -euo pipefail
export GIT_TERMINAL_PROMPT=0
export DOTNET_CLI_TELEMETRY_OPTOUT=1
export DOTNET_NOLOGO=1
if ! command -v git >/dev/null || ! command -v dotnet >/dev/null; then
  echo "Need git and the .NET 8 SDK." >&2
  exit 1
fi
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
git clone --depth 1 https://github.com/musical-pig-game/ludodb-clients.git "$work/repo"
dotnet new console -n Run -o "$work/app" --force >/dev/null
dotnet add "$work/app/Run.csproj" reference "$work/repo/csharp/src/LudoDb.Sdk/LudoDb.Sdk.csproj" >/dev/null
cat > "$work/app/Program.cs" << 'EOF'
using LudoDb.Sdk;

namespace LudoDb.Sdk;

public class Example
{
    public static void Main()
    {
        var db = new LudoDb(new LudoDb.Options
        {
            FollowCoalesce = true,
            RateLimit = RateLimit.Paced(),
        });
        var health = db.Health();
        Console.WriteLine(health["catalog"]?["titles"]);
        var card = db.App(730, null);
        Console.WriteLine(card["name"]);
        Console.WriteLine(db.TicketStatus().State);
    }
}
EOF
dotnet run --project "$work/app/Run.csproj" --nologo
