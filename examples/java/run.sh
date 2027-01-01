#!/usr/bin/env bash
# Clone the Java client, compile it, and read health plus app 730.
set -euo pipefail
export GIT_TERMINAL_PROMPT=0
if ! command -v git >/dev/null || ! command -v java >/dev/null || ! command -v javac >/dev/null || ! command -v mvn >/dev/null; then
  echo "Need git, Java 17+, and Maven." >&2
  exit 1
fi
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
git clone --depth 1 https://github.com/musical-pig-game/ludodb-clients.git "$work/repo"
mvn -f "$work/repo/java/pom.xml" -DskipTests -q package dependency:build-classpath \
  -DincludeScope=runtime -Dmdep.outputFile="$work/cp.txt" -Dmaven.repo.local="$work/m2"
sdk_jar=$(find "$work/repo/java/target" -name 'ludodb-sdk-*.jar' ! -name '*-sources.jar' ! -name '*-javadoc.jar' -print -quit)
mkdir -p "$work/src" "$work/classes"
cat > "$work/src/Run.java" << 'EOF'
import com.ludodb.sdk.LudoDb;
import com.ludodb.sdk.RateLimit;

public class Run {
  public static void main(String[] args) {
    LudoDb db = new LudoDb(null, null, false, null, true, 250L, 8, null, RateLimit.paced());
    System.out.println(db.health().path("catalog").path("titles").asInt());
    System.out.println(db.app(730L, null).path("name").asText());
    System.out.println(db.ticketStatus().state);
  }
}
EOF
javac --release 17 -d "$work/classes" -cp "$sdk_jar:$(cat "$work/cp.txt")" "$work/src/Run.java"
java -cp "$work/classes:$sdk_jar:$(cat "$work/cp.txt")" Run
