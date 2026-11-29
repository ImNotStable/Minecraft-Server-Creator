#!/bin/bash
# Prints the next free ADR number (4 digits): one above the highest used in the working tree, on main, or on any
# branch of any remote, so two threads working in parallel don't take the same one. Fetches gitea first, where the open
# branches live (ADR 0151); without gitea (cloud sessions) it checks the refs it has and says so on stderr.
cd "$(git rev-parse --show-toplevel)" || exit 1
# Windows' own timeout.exe can shadow coreutils on PATH: use timeout only when it is the coreutils one.
t=; timeout --version >/dev/null 2>&1 && t="timeout 30"
if ! git remote get-url gitea >/dev/null 2>&1 || ! $t git fetch -q gitea 2>/dev/null; then
  git fetch -q origin 2>/dev/null
  echo "gitea unreachable: checked local branches and origin (main) only; an open gitea branch may hold this number" >&2
fi
{
  ls msc-docs/docs/adr/
  for ref in $(git for-each-ref --format='%(refname)' refs/remotes refs/heads); do
    git ls-tree --name-only "$ref" msc-docs/docs/adr/ 2>/dev/null
  done
} | sed -n 's#^\(.*/\)\{0,1\}\([0-9]\{4\}\)-.*#\2#p' | sort -n | tail -n 1 | awk '{ printf "%04d\n", $1 + 1 }'
