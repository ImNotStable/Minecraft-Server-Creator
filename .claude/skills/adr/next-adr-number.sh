#!/bin/bash
# Prints the next free ADR number (4 digits): one above the highest used in the working tree, on main, or on any
# branch of any remote, so two threads working in parallel don't take the same one. Fetch first for a current answer.
cd "$(git rev-parse --show-toplevel)" || exit 1
{
  ls msc-docs/docs/adr/
  for ref in $(git for-each-ref --format='%(refname)' refs/remotes refs/heads); do
    git ls-tree --name-only "$ref" msc-docs/docs/adr/ 2>/dev/null
  done
} | sed -n 's#^\(.*/\)\{0,1\}\([0-9]\{4\}\)-.*#\2#p' | sort -n | tail -n 1 | awk '{ printf "%04d\n", $1 + 1 }'
