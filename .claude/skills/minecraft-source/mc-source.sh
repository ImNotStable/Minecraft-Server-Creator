#!/bin/bash
# Reads Minecraft's own (server) classes, decompiled locally by Loom, for reference while writing agent or stdlib code.
# Usage: mc-source.sh find <regex>              class files whose path matches, e.g. 'ServerLevel|ChunkMap'
#        mc-source.sh grep <regex> [path-glob]   matching lines, as path:line: text (at most 60)
#        mc-source.sh show <Class|path> [a] [b]  lines a..b (default 1..120) of one class, with line numbers
# The first call runs :msc-agent-fabric:genSources (about a minute) when the sources jar is missing. The jar stays in
# the ignored .gradle/ folder: never copy Mojang code into the repository (CLAUDE.md, EULA rule).
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"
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
  src="$PWD/$jar"
  if command -v unzip >/dev/null; then
    (cd "$dir" && unzip -qo "$src" 'net/*' 'com/mojang/*' >/dev/null 2>&1 || true)
  else # Git Bash on Windows may lack unzip; the JDK's jar tool is always there
    (cd "$dir" && "${JAVA_HOME:+$JAVA_HOME/bin/}jar" xf "$src" net com/mojang)
  fi
  [ -d "$dir/net" ] || { echo "mc-source: could not unpack $jar" >&2; rm -rf "$dir"; exit 1; }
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
