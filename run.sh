#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

"$ROOT_DIR/build.sh"

java \
  -cp "$ROOT_DIR/out:$ROOT_DIR/lib/mysql-connector-j-9.3.0.jar:$ROOT_DIR/lib/gson-2.13.1.jar" \
  main.Exec
