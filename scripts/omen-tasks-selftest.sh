#!/usr/bin/env bash
# Feeds fixed path lists to omen-tasks.sh and compares the output.
set -u
here=$(cd "$(dirname "$0")" && pwd); fail=0
check() { # name, paths, expected
  got=$(printf '%s\n' "$2" | bash "$here/omen-tasks.sh" -)
  [ "$got" = "$3" ] || { echo "FAIL $1"; echo "want: $3"; echo "got:  $got"; fail=1; }
}
check template-doc "msc-templates/minestom-server/CLAUDE.md" ":msc-templates:test"
check stdlib-java "msc-stdlib-minestom/src/main/java/A.java" ":msc-stdlib-minestom:test :msc-templates:test
reminder: run scripts/stdlib-graph.sh on omen and commit graph.json + sources.sha256"
check tool "msc-core/src/main/java/io/github/imnotstable/msc/core/tools/X.java" ":msc-core:test checkToolDocs
reminder: regenerate tools.md on omen (toolDocs)"
check build "gradle/libs.versions.toml
msc-docs/docs/plan.md" ":msc-core:repoChecks"
check none "scripts/foo.sh" ""
[ $fail = 0 ] && echo "omen-tasks selftest ok"; exit $fail
