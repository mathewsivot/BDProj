#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUT_DIR="$ROOT_DIR/out"

rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

javac \
  -cp "$ROOT_DIR/lib/mysql-connector-j-9.3.0.jar:$ROOT_DIR/lib/gson-2.13.1.jar" \
  -d "$OUT_DIR" \
  $(find "$ROOT_DIR/src" -name '*.java' | sort)
