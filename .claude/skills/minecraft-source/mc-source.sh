#!/bin/bash
# Reads Minecraft's own (server) classes, decompiled locally by Loom, for reference while writing agent or stdlib code.
# Usage: mc-source.sh find <regex>              class files whose path matches, e.g. 'ServerLevel|ChunkMap'
#        mc-source.sh grep <regex> [path-glob]   matching lines, as path:line: text (at most 60)
#        mc-source.sh show <Class|path> [a] [b]  lines a..b (default 1..120) of one class, with line numbers
#        mc-source.sh doctor                     which unpackers this shell has (unzip, jar, python, PowerShell)
# The first call runs :msc-agent-fabric:genSources (about a minute) when the sources jar is missing. The jar stays in
# the ignored .gradle/ folder: never copy Mojang code into the repository (CLAUDE.md, EULA rule).
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"
# Unpackers in order: unzip, jar on PATH, newest JDK in ~/.gradle/jdks, JAVA_HOME, python zipfile, PowerShell.
jar_tool() { # prints a jar executable from the JDK locations, or nothing
  local j
  for j in "$(ls -d "$HOME"/.gradle/jdks/*/bin/jar{,.exe} 2>/dev/null | sort -t- -k2,2n | tail -n 1)" "${JAVA_HOME:+$JAVA_HOME/bin/jar}"; do
    [ -n "$j" ] && [ -x "$j" ] && { echo "$j"; return; }
  done
}
py_tool() { local p; for p in python3 python py; do command -v "$p" >/dev/null && "$p" -c 1 >/dev/null 2>&1 && { echo "$p"; return; }; done; }
unpackers() { # one "name" per usable unpacker, best first
  command -v unzip >/dev/null && echo unzip
  command -v jar >/dev/null && echo jar-path
  [ -n "$(jar_tool)" ] && echo "jar-jdk $(jar_tool)"
  [ -n "$(py_tool)" ] && echo "python $(py_tool)"
  command -v powershell.exe >/dev/null && echo powershell
  return 0
}
unpack_hint() { # the command a person can run by hand
  echo "unzip -qo '$1' 'net/*' 'com/mojang/*' -d '$2'   (or: python -I -m zipfile -e '$1' '$2')"
}
unpack() { # unpack <jar> <dir>: try each unpacker until net/ appears
  local src="$1" dst="$2" u
  while read -r u; do
    case "$u" in
      unzip) unzip -qo "$src" 'net/*' 'com/mojang/*' -d "$dst" >/dev/null 2>&1 || true ;;
      jar-path) (cd "$dst" && jar xf "$src" net com/mojang) >/dev/null 2>&1 || true ;;
      jar-jdk*) (cd "$dst" && "${u#jar-jdk }" xf "$src" net com/mojang) >/dev/null 2>&1 || true ;;
      python*) "${u#python }" -I -m zipfile -e "$src" "$dst" >/dev/null 2>&1 || true ;;
      powershell) local z="$dst/src.zip"; cp "$src" "$z" # Expand-Archive wants a .zip name
        powershell.exe -NoProfile -Command "Expand-Archive -Force -LiteralPath '$(cygpath -w "$z" 2>/dev/null || echo "$z")' -DestinationPath '$(cygpath -w "$dst" 2>/dev/null || echo "$dst")'" >/dev/null 2>&1 || true
        rm -f "$z" ;;
    esac
    [ -d "$dst/net" ] && return 0
  done < <(unpackers)
  return 1
}
if [ "${1:-}" = doctor ]; then
  u="$(unpackers)"; [ -n "$u" ] || { echo "mc-source: no unpacker found. Install unzip or a JDK, or Python 3." >&2; exit 1; }
  echo "unpackers, in the order tried:"; echo "$u" | sed 's/^/  /'; exit 0
fi
find_jar() { find .gradle/loom-cache -path '*net/minecraft/minecraft-*' -name '*-sources.jar' 2>/dev/null | sort | tail -n 1; }
jar="$(find_jar)"
if [ -z "$jar" ]; then
  echo "mc-source: decompiling Minecraft once (./gradlew :msc-agent-fabric:genSources)..." >&2
  ./gradlew -q :msc-agent-fabric:genSources >&2
  jar="$(find_jar)"
  [ -n "$jar" ] || { echo "mc-source: no sources jar after genSources" >&2; exit 1; }
fi
dir="${TMPDIR:-/tmp}/msc-mc-source/$(basename "$jar" .jar)"
if [ ! -d "$dir/net" ]; then
  mkdir -p "$dir"
  unpack "$PWD/$jar" "$dir" || { echo "mc-source: could not unpack $jar. Run: $(unpack_hint "$PWD/$jar" "$dir")" >&2; rm -rf "$dir"; exit 1; }
fi
cmd="${1:-}"; shift || true
case "$cmd" in
  find) (cd "$dir" && find . -name '*.java' | sed 's#^\./##' | grep -E "${1:?regex}" | head -n 40) ;;
  grep) (cd "$dir" && grep -rnE --include="${2:-*.java}" "${1:?regex}" . | sed 's#^\./##' | cut -c1-200 | head -n 60) ;;
  show)
    target="${1:?class}"
    case "$target" in
      */*) file="$target" ;;
      *) file="$(cd "$dir" && find . -name "${target##*.}.java" | sed 's#^\./##' | head -n 1)" ;;
    esac
    [ -n "$file" ] && [ -f "$dir/$file" ] || { echo "mc-source: no class $target" >&2; exit 1; }
    echo "== $file ($(basename "$jar"))"
    awk -v a="${2:-1}" -v b="${3:-120}" 'NR >= a && NR <= b { printf "%5d  %s\n", NR, $0 }' "$dir/$file" ;;
  *) sed -n '2,6p' "$0" | sed 's/^# //'; exit 2 ;;
esac
