#!/usr/bin/env bash
# Rebuilds the graphify graphs of msc-stdlib that the templates ship in libs/stdlib/graphify-out/ (ADR 0066).
# Run after changing msc-stdlib or an adapter; msc-templates' StdlibGraphTest fails until you do.
# Needs graphify on PATH (local AST extraction, no API key).
# `scripts/stdlib-graph.sh --check` needs only python3: it names each platform whose graph is stale against the sources in
# this checkout (exit 1 if any), with no Gradle. To test a branch against main: merge, then run it on the merge.
# `scripts/pr-precheck.sh <ref>` does that for a branch merged into gitea/main, read-only and with no checkout.
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
platforms="paper minestom fabric velocity bungeecord neoforge forge"
if [ "${1:-}" = "--check" ]; then exec python3 "$root/scripts/stdlib-hash.py" check "$root" $platforms; fi
out="$root/msc-templates/src/main/stdlib-graphs"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
# The sources jars are what the templates ship (the mod loaders' include the shared msc-stdlib-vanilla code).
tasks=":msc-stdlib:stdlibRepo"
for platform in $platforms; do tasks="$tasks :msc-stdlib-$platform:stdlibRepo"; done
(cd "$root" && ./gradlew -q $tasks)
for platform in $platforms; do
  dir="$work/$platform"
  mkdir -p "$dir/src"
  # The same layout the templates ship: libs/stdlib/src/<module>/<package path>.
  for module in msc-stdlib "msc-stdlib-$platform"; do
    mkdir -p "$dir/src/$module"
    # Unpack everything, then keep only .java: Git Bash's unzip on Windows matches no pattern.
    unzip -q -o "$(ls "$root/$module"/build/repo/io/github/imnotstable/msc/"$module"/*/*-sources.jar)" -d "$dir/src/$module"
    find "$dir/src/$module" -type f ! -name '*.java' -delete
  done
  (cd "$dir" && graphify update . > /dev/null)
  mkdir -p "$out/$platform"
  cp "$dir/graphify-out/graph.json" "$out/$platform/graph.json"
  # Drop the date line so an unchanged library gives an unchanged file.
  # Graphify heading "God Nodes" is renamed in our copies (ADR 0158); this step keeps the rename on every regeneration.
  grep -v '^# Graph Report' "$dir/graphify-out/GRAPH_REPORT.md" | sed 's/^## God Nodes (/## Hub nodes (/' > "$out/$platform/GRAPH_REPORT.md"
  # What StdlibGraphTest compares with the sources a template ships, to catch a stale graph.
  python3 "$root/scripts/stdlib-hash.py" tree "$dir/src" > "$out/$platform/sources.sha256"
  echo "$platform: $(python3 -c "import json,sys; g=json.load(open('$out/$platform/graph.json')); print(len(g['nodes']), 'nodes')")"
done
