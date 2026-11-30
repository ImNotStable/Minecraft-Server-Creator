#!/usr/bin/env bash
# Feeds fixed path lists to omen-tasks.sh and compares the output.
set -u
here=$(cd "$(dirname "$0")" && pwd); fail=0
check() { # name, paths, expected
  got=$(printf '%s' "$2" | bash "$here/omen-tasks.sh" -)
  [ "$got" = "$3" ] || { echo "FAIL $1"; echo "want: $3"; echo "got:  $got"; fail=1; }
}
check template-doc "msc-templates/minestom-server/CLAUDE.md" ":msc-templates:test :msc-core:repoChecks"
check stdlib-java "msc-stdlib-minestom/src/main/java/A.java" ":msc-stdlib-minestom:test :msc-templates:test :msc-core:repoChecks
reminder: run scripts/stdlib-graph.sh on omen and commit graph.json + sources.sha256"
check tool "msc-core/src/main/java/io/github/imnotstable/msc/core/tools/X.java" ":msc-core:test :msc-core:checkToolDocs :msc-core:repoChecks
reminder: regenerate tools.md on omen (toolDocs); while omen is down, hand-match the row and the tool-list line (tools.md near line 23): characters += JSON-escaped length of the added text, tokens = (chars + 3) / 4: Linux CI's checkToolDocs fails on any difference"
check build "gradle/libs.versions.toml
msc-docs/docs/plan.md" ":msc-core:repoChecks"
check script "scripts/foo.sh" ":msc-core:repoChecks"
check agent-vanilla "msc-agent-vanilla/src/main/java/A.java" ":msc-agent-fabric:test :msc-agent-neoforge:test :msc-agent-forge:test :msc-core:repoChecks"
check stdlib-vanilla "msc-stdlib-vanilla/src/main/java/A.java" ":msc-stdlib-fabric:test :msc-stdlib-neoforge:test :msc-stdlib-forge:test :msc-templates:test :msc-core:repoChecks
reminder: run scripts/stdlib-graph.sh on omen and commit graph.json + sources.sha256"
check none "" ""
[ $fail = 0 ] && echo "omen-tasks selftest ok"; exit $fail
