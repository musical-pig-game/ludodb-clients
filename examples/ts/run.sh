#!/usr/bin/env bash
# Clone the TypeScript client, compile it, and read health plus app 730.
set -euo pipefail
export GIT_TERMINAL_PROMPT=0
if ! command -v git >/dev/null || ! command -v node >/dev/null || ! command -v npm >/dev/null; then
  echo "Need git, Node 20+, and npm." >&2
  exit 1
fi
node_major=$(node -p "process.versions.node.split('.')[0]")
if [ "$node_major" -lt 20 ]; then
  echo "Need Node 20+." >&2
  exit 1
fi
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
git clone --depth 1 https://github.com/musical-pig-game/ludodb-clients.git "$work/repo"
cd "$work/repo/typescript"
npm ci
npx tsc -p tsconfig.json
mkdir "$work/app"
cd "$work/app"
npm init -y >/dev/null
npm pkg set type=module >/dev/null
npm install --no-fund --no-audit "$work/repo/typescript"
cat > main.js << 'EOF'
import { LudoDb } from "ludodb-sdk";

const db = new LudoDb({ followCoalesce: true, rateLimit: true });
const health = await db.health();
console.log(health.catalog?.titles);
const card = await db.app(730);
console.log(card.name);
console.log(db.ticketStatus());
EOF
node main.js
