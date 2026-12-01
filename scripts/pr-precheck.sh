#!/usr/bin/env bash
# Read-only merge check of a branch against gitea/main: commits, stat, conflicts, and which stdlib graphs go stale after
# the merge (no checkout, no Gradle). Usage: scripts/pr-precheck.sh <ref> [base, default gitea/main]
# Exit 0 clean; 1 conflict or stale graph; 2 usage error. Needs git (2.38+) and python3. It does not fetch: run `git fetch gitea` first.
set -euo pipefail
[ $# -ge 1 ] && [ $# -le 2 ] || { echo "usage: $0 <ref> [base] (run git fetch gitea first)" >&2; exit 2; }
root="$(cd "$(dirname "$0")/.." && pwd)"
ref="$1"; base="${2:-gitea/main}"
git -C "$root" rev-parse --verify -q "$ref^{commit}" > /dev/null || { echo "unknown ref: $ref" >&2; exit 2; }
git -C "$root" rev-parse --verify -q "$base^{commit}" > /dev/null || { echo "unknown base: $base" >&2; exit 2; }
py=python3; "$py" -c '' 2> /dev/null || py=python # Windows' python3 may be the Store alias
platforms=(paper minestom fabric velocity bungeecord neoforge forge)
echo "== commits in $base..$ref"; git -C "$root" log --oneline "$base..$ref"
echo "== stat $base...$ref"; git -C "$root" diff --stat "$base...$ref" | tail -n 40
echo "== conflicts"
set +e; merged="$(git -C "$root" merge-tree --write-tree --name-only "$base" "$ref")"; mrc=$?; set -e
if [ "$mrc" -ne 0 ]; then
  echo "CONFLICT:"; echo "$merged" | tail -n +2 | sed '/^$/q'; echo "graphs: not checked (conflict)"; exit 1
fi
echo none
echo "== stdlib graphs after the merge"
work="$(mktemp -d)"; trap 'rm -rf "$work"' EXIT
dirs=(msc-stdlib msc-stdlib-vanilla msc-templates/src/main/stdlib-graphs)
for p in "${platforms[@]}"; do dirs+=("msc-stdlib-$p"); done
# A tree id has no commit metadata; the hash reads only paths and contents.
git -C "$root" archive "$(echo "$merged" | head -n 1)" "${dirs[@]}" | tar -x -C "$work"
"$py" "$root/scripts/stdlib-hash.py" check "$work" "${platforms[@]}"
