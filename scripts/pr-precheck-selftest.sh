#!/usr/bin/env bash
# Self-check of pr-precheck.sh: a temp branch that edits one minestom source gives exactly minestom STALE; HEAD is clean.
# Uses a temp index and a temp ref only; the working tree and the current branch are untouched.
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
bash "$root/scripts/pr-precheck.sh" HEAD HEAD > /dev/null || { echo "FAIL: HEAD not clean"; exit 1; }
f="$(cd "$root" && git ls-files 'msc-stdlib-minestom/src/main/java/*.java' | head -1)"
idx="$(mktemp -u)"; trap 'rm -f "$idx"; git -C "$root" update-ref -d refs/selftest/pr-precheck' EXIT
export GIT_INDEX_FILE="$idx"
git -C "$root" read-tree HEAD
blob="$( (git -C "$root" show "HEAD:$f"; echo "// touched") | git -C "$root" hash-object -w --stdin)"
git -C "$root" update-index --cacheinfo "100644,$blob,$f"
commit="$(git -C "$root" commit-tree "$(git -C "$root" write-tree)" -p HEAD -m selftest)"
unset GIT_INDEX_FILE
git -C "$root" update-ref refs/selftest/pr-precheck "$commit"
out="$(bash "$root/scripts/pr-precheck.sh" refs/selftest/pr-precheck HEAD || true)"
if [ "$(echo "$out" | grep -c STALE)" != 1 ] || ! echo "$out" | grep -q "^minestom STALE"; then echo "FAIL: $out"; exit 1; fi
echo ok
