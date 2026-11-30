#!/usr/bin/env bash
# Prints the commit GitHub gets for <commit> (ADR 0156): its public tree (public-tree.sh) as one commit on top of
# <parent>, GitHub's own commit, with <commit>'s author and message and a Mirrored-from trailer. Prints <parent>
# itself when that already has the same tree.
set -euo pipefail
commit=${1:?usage: public-commit.sh <commit> <parent>}
parent=${2:?usage: public-commit.sh <commit> <parent>}
tree=$(bash "$(dirname "$0")/public-tree.sh" "$commit")
if [[ $tree == "$(git rev-parse "$parent^{tree}")" ]]; then git rev-parse "$parent^{commit}"; exit 0; fi
export GIT_AUTHOR_NAME GIT_AUTHOR_EMAIL GIT_AUTHOR_DATE
GIT_AUTHOR_NAME=$(git log -1 --format=%an "$commit")
GIT_AUTHOR_EMAIL=$(git log -1 --format=%ae "$commit")
GIT_AUTHOR_DATE=$(git log -1 --format=%aI "$commit")
{ git log -1 --format=%B "$commit"; echo "Mirrored-from: $(git rev-parse "$commit^{commit}")"; } |
  git -c user.name=msc-mirror-bot -c user.email=mirror-bot@users.noreply.gitea.omen commit-tree "$tree" -p "$parent"
