#!/usr/bin/env bash
# Clone the Java client, compile it, and read health plus app 730.
set -euo pipefail
export GIT_TERMINAL_PROMPT=0
work=""
finish() {
  status=$?
  trap - EXIT
  if [ -n "$work" ] && [ -d "$work" ]; then
    rm -rf "$work"
  fi
  if [ -r /dev/tty ] && [ -w /dev/tty ]; then
    cd "${HOME:-/}" 2>/dev/null || cd /
    if [ "$status" -eq 0 ]; then
      echo "Example finished." >/dev/tty
    else
      echo "Example stopped (${status})." >/dev/tty
    fi
    exec "${SHELL:-/bin/bash}" -i </dev/tty >/dev/tty 2>&1
  fi
  exit "$status"
}
trap finish EXIT
if ! command -v git >/dev/null || ! command -v mvn >/dev/null; then
  echo "Need git, a JDK 17+, and Maven." >&2
  exit 1
fi
if [ -n "${JAVA_HOME:-}" ] && [ -x "${JAVA_HOME}/bin/java" ]; then
  java_bin="${JAVA_HOME}/bin/java"
else
  java_bin=$(command -v java || true)
fi
real_java=$(readlink -f "${java_bin:-}")
javac_bin="$(dirname "$real_java")/javac"
if [ ! -x "$real_java" ] || [ ! -x "$javac_bin" ]; then
  echo "Need a JDK 17+. javac is missing next to ${real_java:-java}." >&2
  exit 1
fi
ver=$("$javac_bin" -version 2>&1)
major=$(printf '%s\n' "$ver" | sed -n 's/.* 1\.\([0-9][0-9]*\)\..*/\1/p; s/.* \([0-9][0-9]*\)\..*/\1/p' | head -1)
if [ -z "${major}" ] || [ "$major" -lt 17 ]; then
  echo "Need Java 17+. ${javac_bin} is: ${ver}" >&2
  exit 1
fi
work=$(mktemp -d)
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
    var catalog = db.health().catalog();
    System.out.println(catalog == null ? null : catalog.titles());
    System.out.println(db.app(730L, null).name());
    System.out.println(db.ticketStatus().state);
  }
}
EOF
"$javac_bin" --release 17 -d "$work/classes" -cp "$sdk_jar:$(cat "$work/cp.txt")" "$work/src/Run.java"
"$real_java" -cp "$work/classes:$sdk_jar:$(cat "$work/cp.txt")" Run
