#!/usr/bin/env bash
# Rebuilds the graphify graphs of msc-stdlib that the templates ship in libs/stdlib/graphify-out/ (ADR 0066).
# Run after changing msc-stdlib or an adapter; msc-templates' StdlibGraphTest fails until you do.
# Needs graphify on PATH (local AST extraction, no API key).
# `scripts/stdlib-graph.sh --check` needs only python3: it names each platform whose graph is stale against the sources in
# this checkout (exit 1 if any), with no Gradle. To test a branch against main: merge, then run it on the merge.
# The hash in sources.sha256 always comes from the checkout (stdlib-hash.py sum); the Gradle path first exits 1, naming the
# files, if the unpacked sources jars differ from the checkout.
# `--from-sources` skips Gradle and the sources jars: it lays the same files out from this checkout (stdlib-hash.py write).
# `scripts/stdlib-graph-remerge.sh <branch>` merges gitea/main and redoes the graphs in one commit (no conflict rounds).
# `scripts/pr-precheck.sh <ref>` does that for a branch merged into gitea/main, read-only and with no checkout.
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
platforms="paper minestom fabric velocity bungeecord neoforge forge"
case "${1:-}" in ""|--check|--from-sources) ;; *) echo "unknown argument: $1 (use --check or --from-sources)" >&2; exit 2 ;; esac
if [ "${1:-}" = "--check" ]; then exec python3 "$root/scripts/stdlib-hash.py" check "$root" $platforms; fi
out="$root/msc-templates/src/main/stdlib-graphs"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
# The sources jars are what the templates ship (the mod loaders' include the shared msc-stdlib-vanilla code).
if [ "${1:-}" != "--from-sources" ]; then
  tasks=":msc-stdlib:stdlibRepo"
  for platform in $platforms; do tasks="$tasks :msc-stdlib-$platform:stdlibRepo"; done
  (cd "$root" && ./gradlew -q $tasks)
fi
for platform in $platforms; do
  dir="$work/$platform"
  mkdir -p "$dir/src"
  # The same layout the templates ship: libs/stdlib/src/<module>/<package path>.
  if [ "${1:-}" = "--from-sources" ]; then
    py=python3; "$py" -c '' 2> /dev/null || py=python
    "$py" "$root/scripts/stdlib-hash.py" write "$root" "$platform" "$dir/src"
  else for module in msc-stdlib "msc-stdlib-$platform"; do
    mkdir -p "$dir/src/$module"
    # Unpack everything, then keep only .java: Git Bash's unzip on Windows matches no pattern.
    unzip -q -o "$(ls "$root/$module"/build/repo/io/github/imnotstable/msc/"$module"/*/*-sources.jar)" -d "$dir/src/$module"
    find "$dir/src/$module" -type f ! -name '*.java' -delete
  done; fi
  if [ "${1:-}" != "--from-sources" ] && [ "$(python3 "$root/scripts/stdlib-hash.py" tree "$dir/src")" != "$(python3 "$root/scripts/stdlib-hash.py" sum "$root" "$platform")" ]; then
    echo "sources jar differs from the checkout for $platform; rebuild, or use --from-sources" >&2
    python3 "$root/scripts/stdlib-hash.py" diff "$root" "$platform" "$dir/src" >&2 || true
    exit 1
  fi
  (cd "$dir" && graphify update . > /dev/null)
  mkdir -p "$out/$platform"
  cp "$dir/graphify-out/graph.json" "$out/$platform/graph.json"
  # Drop the date line so an unchanged library gives an unchanged file.
  # Graphify heading "God Nodes" is renamed in our copies (ADR 0158); this step keeps the rename on every regeneration.
  grep -v '^# Graph Report' "$dir/graphify-out/GRAPH_REPORT.md" | sed 's/^## God Nodes (/## Hub nodes (/' > "$out/$platform/GRAPH_REPORT.md"
  # What StdlibGraphTest compares with the sources a template ships, to catch a stale graph.
  # Hashed from the checkout on both paths (not the unpacked jars), so --check never calls a fresh regeneration stale.
  python3 "$root/scripts/stdlib-hash.py" sum "$root" "$platform" > "$out/$platform/sources.sha256"
  echo "$platform: $(python3 -c "import json,sys; g=json.load(open('$out/$platform/graph.json')); print(len(g['nodes']), 'nodes')")"
done
