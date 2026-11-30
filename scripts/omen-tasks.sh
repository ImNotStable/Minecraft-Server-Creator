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
    # Source folders, not Gradle projects (ADR 0027, ADR 0066): test the projects that compile them.
    msc-agent-vanilla/*) add :msc-agent-fabric:test; add :msc-agent-neoforge:test; add :msc-agent-forge:test ;;
    msc-stdlib-vanilla/*) add :msc-stdlib-fabric:test; add :msc-stdlib-neoforge:test; add :msc-stdlib-forge:test ;;
    msc-*/*) add ":${p%%/*}:test" ;;
  esac
  case "$p" in
    msc-templates/*|msc-stdlib*/src/main/*) add :msc-templates:test ;;
  esac
  case "$p" in
    msc-stdlib*/src/main/*.java) notes="$notes
reminder: run scripts/stdlib-graph.sh on omen and commit graph.json + sources.sha256" ;;
    msc-core/*/tools/*|msc-core/*/tool/*) add :msc-core:checkToolDocs
      notes="$notes
reminder: regenerate tools.md on omen (toolDocs); while omen is down, hand-match the row and the tool-list line (tools.md near line 23): characters += JSON-escaped length of the added text, tokens = (chars + 3) / 4: Linux CI's checkToolDocs fails on any difference" ;;
  esac
done <<< "$paths"
# Every tracked text file feeds repoChecks (DocumentedCommandsTest, LicenseNoticesTest, ...), and it takes seconds.
[ -z "$paths" ] || add :msc-core:repoChecks
echo $tasks
[ -z "$notes" ] || printf '%s\n' "$notes" | sed '/^$/d' | sort -u
