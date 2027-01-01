#!/usr/bin/env bash
# Clone the Python client, install it, and read health plus app 730.
set -euo pipefail
export GIT_TERMINAL_PROMPT=0
if ! command -v git >/dev/null || ! command -v python3 >/dev/null; then
  echo "Need git and Python 3.10+." >&2
  exit 1
fi
python3 -c 'import sys; raise SystemExit(0 if sys.version_info >= (3, 10) else 1)' || {
  echo "Need Python 3.10+." >&2
  exit 1
}
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
git clone --depth 1 https://github.com/musical-pig-game/ludodb-clients.git "$work/repo"
python3 -m venv "$work/venv"
"$work/venv/bin/pip" install --disable-pip-version-check "$work/repo/python"
cat > "$work/main.py" << 'EOF'
from ludodb import LudoDb

db = LudoDb(follow_coalesce=True, rate_limit=True)
health = db.health()
print(health["catalog"]["titles"])
card = db.app(730)
print(card["name"])
print(db.ticket_status())
EOF
"$work/venv/bin/python" "$work/main.py"
