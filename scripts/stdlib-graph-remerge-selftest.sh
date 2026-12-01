#!/usr/bin/env bash
# Self-check of stdlib-graph-remerge.sh on a scratch repo: a conflict in a graph file is resolved to main's side and
# regenerated, a conflict in code stops the merge with the branch untouched. Needs git only.
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
t="$(mktemp -d)"; trap 'rm -rf "$t"' EXIT
export GIT_AUTHOR_NAME=t GIT_AUTHOR_EMAIL=t@t GIT_COMMITTER_NAME=t GIT_COMMITTER_EMAIL=t@t
g=msc-templates/src/main/stdlib-graphs/paper/graph.json
git init -q "$t/up"; cd "$t/up"; git checkout -q -b main
mkdir -p scripts "$(dirname "$g")"; cp "$root/scripts/stdlib-graph-remerge.sh" scripts/
echo base > "$g"; echo base > code.txt; git add -A; git commit -q -m base
git clone -q "$t/up" "$t/w"; cd "$t/w"; git remote rename origin gitea; git checkout -q -b feat
export REMERGE_REGEN="echo regen > $g" REMERGE_CHECK=true
run() { bash scripts/stdlib-graph-remerge.sh feat; }
# 1. graph-only conflict
echo feat > "$g"; git commit -qam feat-graph
(cd "$t/up"; echo main > "$g"; git commit -qam main-graph)
run > /dev/null
[ "$(cat "$g")" = regen ] && git log -1 --format=%s | grep -q '^Regenerate stdlib graphs on main ' || { echo "FAIL: graph conflict"; exit 1; }
# 2. code conflict
echo feat > code.txt; git commit -qam feat-code
(cd "$t/up"; echo main > code.txt; git commit -qam main-code)
before="$(git rev-parse HEAD)"
if run 2> /dev/null; then echo "FAIL: code conflict not stopped"; exit 1; fi
[ "$(git rev-parse HEAD)" = "$before" ] && [ -z "$(git status --porcelain --untracked-files=no)" ] || { echo "FAIL: branch not left clean"; exit 1; }
echo ok
