#!/usr/bin/env bash
# Prints the id of the tree GitHub gets for <commit> (ADR 0156): the commit's tree without the paths its
# .private-paths lists, and with Markdown links into those paths cut down to their text. Writes only git objects.
set -euo pipefail
commit=${1:?usage: public-tree.sh <commit>}
here=$(cd "$(dirname "$0")" && pwd)
list=$(mktemp)
export GIT_INDEX_FILE
GIT_INDEX_FILE=$(mktemp -u)
trap 'rm -f "$list" "$GIT_INDEX_FILE"' EXIT
# A commit from before ADR 0156 (an old release tag) has no list of its own: the current one applies.
git show "$commit:.private-paths" > "$list" 2>/dev/null || cp "$here/../../.private-paths" "$list"
git read-tree "$commit"
grep -v -e '^#' -e '^[[:space:]]*$' "$list" | sed 's#/$##' | tr '\n' '\0' |
  xargs -0 -r git rm -r -q -f --cached --ignore-unmatch --
git -c core.quotePath=false ls-files -s -- '*.md' | while IFS=$' \t' read -r mode blob _ path; do
  new=$(git cat-file blob "$blob" | perl "$here/unlink-private.pl" "$list" "$path" | git hash-object -w --stdin)
  [[ $new == "$blob" ]] || git update-index --cacheinfo "$mode,$new,$path"
done
git write-tree
