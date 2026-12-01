#!/usr/bin/env bash
# Merges gitea/main into <branch> (checked out here) and redoes the stdlib graphs in ONE commit, so two stdlib PRs stop
# costing a conflict round each. Conflicts under msc-templates/src/main/stdlib-graphs/ take main's side; any other
# conflict aborts the merge. Graphs are rebuilt with stdlib-graph.sh --from-sources (no Gradle, no omen, so no SSH),
# then checked with stdlib-graph.sh --check and pr-precheck.sh. Commit "Regenerate stdlib graphs on main <sha>"; no push.
# Usage: scripts/stdlib-graph-remerge.sh <branch>. Env (for the selftest): REMERGE_REGEN, REMERGE_CHECK override the commands.
set -euo pipefail
[ $# -eq 1 ] || { echo "usage: $0 <branch> (run on that branch's worktree)" >&2; exit 2; }
root="$(cd "$(dirname "$0")/.." && pwd)"; cd "$root"
graphs=msc-templates/src/main/stdlib-graphs
[ "$(git rev-parse --abbrev-ref HEAD)" = "$1" ] || { echo "not on branch $1" >&2; exit 2; }
[ -z "$(git status --porcelain --untracked-files=no)" ] || { echo "working tree not clean" >&2; exit 2; }
git fetch -q gitea
main="$(git rev-parse --short gitea/main)"
regen="${REMERGE_REGEN:-bash scripts/stdlib-graph.sh --from-sources}"
check="${REMERGE_CHECK:-bash scripts/stdlib-graph.sh --check && bash scripts/pr-precheck.sh HEAD gitea/main}"
set +e; git merge -q --no-commit --no-ff gitea/main > /dev/null; set -e
trap 'git merge --abort 2> /dev/null || true' ERR
bad="$(git diff --name-only --diff-filter=U | grep -v "^$graphs/" || true)"
if [ -n "$bad" ]; then git merge --abort; echo "conflict outside the graphs, merge aborted:" >&2; echo "$bad" >&2; exit 1; fi
for f in $(git diff --name-only --diff-filter=U); do git checkout -q --theirs -- "$f" 2> /dev/null || git rm -q -f -- "$f"; done
eval "$regen" > /dev/null
git add -A -- "$graphs"
[ -n "$(git status --porcelain --untracked-files=no)" ] || { echo "nothing to do: $1 contains main $main and its graphs are fresh"; exit 0; }
trap - ERR
# Flux and omen only; a cloud session would use the Co-Authored-By trailer instead (CLAUDE.md).
git commit -q --author="ImNotStable <51060503+ImNotStable@users.noreply.github.com>" -m "Regenerate stdlib graphs on main $main"
eval "$check" || { echo "committed, but checks failed (see above)" >&2; exit 1; }
echo "ok: $(git rev-parse --short HEAD) (push it yourself)"
