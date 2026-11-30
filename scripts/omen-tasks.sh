#!/usr/bin/env bash
# Prints the Gradle tasks a branch needs on omen (for hive/bin/remote-gradle.sh), then reminder lines.
# Usage: scripts/omen-tasks.sh [base]   (default gitea/main; base "-" reads paths from stdin, for the self-test)
set -eu
base=${1:-gitea/main}
if [ "$base" = "-" ]; then paths=$(cat); else paths=$(git diff --name-only "$base...HEAD"); fi
tasks=" "; notes=""
add() { case "$tasks" in *" $1 "*) ;; *) tasks="$tasks$1 ";; esac; }
while IFS= read -r p; do
  case "$p" in
    msc-docs/*) ;;
    msc-*/*) add ":${p%%/*}:test" ;;
  esac
  case "$p" in
    msc-templates/*|msc-stdlib*/src/main/*) add :msc-templates:test ;;
  esac
  case "$p" in
    msc-stdlib*/src/main/*.java) notes="$notes
reminder: run scripts/stdlib-graph.sh on omen and commit graph.json + sources.sha256" ;;
    msc-core/*/tools/*|msc-core/*/tool/*) add checkToolDocs
      notes="$notes
reminder: regenerate tools.md on omen (toolDocs)" ;;
  esac
  case "$p" in
    settings.gradle.kts|gradle/*|build-logic/*|msc-docs/*.md|.claude/*|CLAUDE.md) add :msc-core:repoChecks ;;
  esac
done <<< "$paths"
echo $tasks
[ -z "$notes" ] || printf '%s\n' "$notes" | sed '/^$/d' | sort -u
