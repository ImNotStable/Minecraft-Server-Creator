#!/usr/bin/env bash
# Checks public-tree.sh and unlink-private.pl on a throwaway repository (ADR 0156). Run by ci.yml.
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
repo=$(mktemp -d)
trap 'rm -rf "$repo"' EXIT
cd "$repo"
git init -q
git config core.autocrlf false
mkdir -p docs/adr mod notes
printf '.private-paths\nCLAUDE.md\ndocs/adr/\n' > .private-paths
echo rules > CLAUDE.md
echo decision > docs/adr/0001-x.md
echo code > mod/Main.java
cat > README.md <<'MD'
See [ADR 1](docs/adr/0001-x.md#why), [rules](CLAUDE.md), [code](mod/Main.java) and [site](https://example.com/CLAUDE.md).
MD
echo 'Up: [ADR](../docs/adr/0001-x.md), [web](https://github.com/ImNotStable/Minecraft-Server-Creator/blob/main/docs/adr/0001-x.md), [adr2](../docs/adr2.md).' > mod/README.md
cat > mod/refs.md <<'MD'
Ref [ADR][a], [again][A], [a][], [pub][b] and [x](../docs/adr/0001-x.md "why") and [y](mod/Main.java "t") and <a href="../docs/adr/0001-x.md">html</a> or <a class="c" href='../CLAUDE.md'>two</a>, <a href="https://example.com/">web</a>.

[a]: ../docs/adr/0001-x.md "title"
[b]: Main.java
MD
git add -A
git -c user.name=t -c user.email=t@t commit -qm init
tree=$(bash "$here/public-tree.sh" HEAD)
files=$(git ls-tree -r --name-only "$tree" | tr '\n' ' ')
want='README.md mod/Main.java mod/README.md mod/refs.md '
[[ $files == "$want" ]] || { echo "public tree has: $files; want: $want"; exit 1; }
readme=$(git cat-file blob "$tree:README.md")
[[ $readme == 'See ADR 1, rules, [code](mod/Main.java) and [site](https://example.com/CLAUDE.md).' ]] || { echo "README: $readme"; exit 1; }
sub=$(git cat-file blob "$tree:mod/README.md")
[[ $sub == 'Up: ADR, web, [adr2](../docs/adr2.md).' ]] || { echo "mod/README: $sub"; exit 1; }
refs=$(git cat-file blob "$tree:mod/refs.md")
want_refs='Ref ADR, again, a, [pub][b] and x and [y](mod/Main.java "t") and html or two, <a href="https://example.com/">web</a>.

[b]: Main.java'
[[ $refs == "$want_refs" ]] || { echo "mod/refs: $refs"; exit 1; }
pub=$(bash "$here/public-commit.sh" HEAD HEAD)
[[ $(git rev-parse "$pub^{tree}") == "$tree" && $(git rev-parse "$pub^") == $(git rev-parse HEAD) ]] || { echo "public commit"; exit 1; }
git log -1 --format=%B "$pub" | grep -qx "Mirrored-from: $(git rev-parse HEAD)" || { echo "no Mirrored-from trailer"; exit 1; }
[[ $(bash "$here/public-commit.sh" HEAD "$pub") == "$pub" ]] || { echo "an unchanged tree made a new commit"; exit 1; }
[[ -z $(git status --porcelain) ]] || { echo "the work tree or index changed"; exit 1; }
echo "public-tree selftest: ok"
