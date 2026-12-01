#!/usr/bin/env bash
# Self-check of `stdlib-graph.sh --check`: fresh on this checkout, and exactly the touched platform stale after an edit.
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
bash "$root/scripts/stdlib-graph.sh" --check > /dev/null || { echo "FAIL: checkout not fresh"; exit 1; }
f="$(ls "$root"/msc-stdlib-minestom/src/main/java/io/github/imnotstable/msc/stdlib/minestom/*.java | head -1)"
cp "$f" "$f.bak"; trap 'mv "$f.bak" "$f"' EXIT
echo "// touched" >> "$f"
out="$(bash "$root/scripts/stdlib-graph.sh" --check || true)"
[ "$(echo "$out" | grep -c STALE)" = 1 ] && echo "$out" | grep -q '^minestom STALE' || { echo "FAIL: $out"; exit 1; }
echo "ok"
