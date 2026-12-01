#!/usr/bin/env bash
# Self-check of `stdlib-graph.sh --check`: fresh on this checkout, and exactly the touched platform stale after an edit.
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
bash "$root/scripts/stdlib-graph.sh" --check > /dev/null || { echo "FAIL: checkout not fresh"; exit 1; }
f="$(ls "$root"/msc-stdlib-minestom/src/main/java/io/github/imnotstable/msc/stdlib/minestom/*.java | head -1)"
cp "$f" "$f.bak"; trap 'mv "$f.bak" "$f"' EXIT
echo "// touched" >> "$f"
out="$(bash "$root/scripts/stdlib-graph.sh" --check || true)"
[ "$(echo "$out" | grep -c STALE)" = 1 ] && echo "$out" | grep -q '^minestom STALE' || { echo "FAIL: $out"; exit 1; }
echo "ok"
# The written hash is the checkout's digest, the same one --check compares, and `tree` of the laid-out files agrees.
py=python3; "$py" -c '' 2> /dev/null || py=python
d="$(mktemp -d)"; trap 'rm -rf "$d"; mv "$f.bak" "$f" 2>/dev/null || true' EXIT
for p in paper fabric; do
  "$py" "$root/scripts/stdlib-hash.py" write "$root" "$p" "$d/$p"
  [ "$("$py" "$root/scripts/stdlib-hash.py" sum "$root" "$p")" = "$("$py" "$root/scripts/stdlib-hash.py" tree "$d/$p")" ] || { echo "FAIL: sum != tree for $p"; exit 1; }
done
# A jar that differs from the checkout is named by `diff` (exit 1), which stdlib-graph.sh turns into its exit 1.
"$py" "$root/scripts/stdlib-hash.py" diff "$root" paper "$d/paper" > /dev/null || { echo "FAIL: diff on equal trees"; exit 1; }
f2="$(cd "$d/paper" && find . -name '*.java' -print -quit)"; echo "// jar" >> "$d/paper/$f2"
out="$("$py" "$root/scripts/stdlib-hash.py" diff "$root" paper "$d/paper")" && { echo "FAIL: diff missed a change"; exit 1; }
[ "$out" = "${f2#./}" ] || { echo "FAIL: diff named '$out'"; exit 1; }
# A CRLF working copy hashes like the LF file git commits.
rm -rf "$d/paper"; "$py" "$root/scripts/stdlib-hash.py" write "$root" paper "$d/paper"
f3="$d/paper/$(cd "$d/paper" && find . -name '*.java' -print -quit)"
"$py" -c 'import sys; p = sys.argv[1]; d = open(p, "rb").read(); open(p, "wb").write(d.replace(b"\n", b"\r\n"))' "$f3"
[ "$("$py" "$root/scripts/stdlib-hash.py" sum "$root" paper)" = "$("$py" "$root/scripts/stdlib-hash.py" tree "$d/paper")" ] || { echo "FAIL: CRLF changed the hash"; exit 1; }
echo "ok sum"
