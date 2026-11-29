#!/bin/bash
# Stop hook (ADR 0128): CLAUDE.md says every change comes with tests. When a session is about to stop with production
# Java changed on its branch (committed since origin/main, staged, unstaged or new) but no test file changed, it asks
# once to add a test or say why none is needed. It asks once per set of changed files (remembered in .git), never
# while a Stop hook already continued the session, and does nothing outside a git checkout or without Python.
cd "${CLAUDE_PROJECT_DIR:-.}" 2>/dev/null || exit 0
git rev-parse --git-dir >/dev/null 2>&1 || exit 0
py="$(command -v python3 || command -v python)" || exit 0
exec "$py" -c '
import hashlib, json, os, re, subprocess, sys
try:
    event = json.load(sys.stdin)
except ValueError:
    event = {}
if event.get("stop_hook_active"):
    sys.exit(0)
def git(*args):
    r = subprocess.run(["git", *args], capture_output=True, text=True)
    return r.stdout.split("\n") if r.returncode == 0 else []
changed = set(git("diff", "--name-only", "HEAD")) | set(git("ls-files", "--others", "--exclude-standard"))
base = git("merge-base", "HEAD", "origin/main")
if base and base[0]:
    changed |= set(git("diff", "--name-only", base[0], "HEAD"))
main = sorted(f for f in changed if re.match(r"(msc-[^/]+|build-logic)/src/main/.*\.(java|kt)$", f))
tests = [f for f in changed if "/src/test/" in f or "/src/testFixtures/" in f]
if not main or tests:
    sys.exit(0)
key = hashlib.sha1("\n".join(main).encode()).hexdigest()
marker = os.path.join(git("rev-parse", "--git-dir")[0], "msc-tests-asked")
try:
    asked = open(marker).read().split()
except OSError:
    asked = []
if key in asked:
    sys.exit(0)
with open(marker, "w") as f:
    f.write("\n".join((asked + [key])[-50:]))
modules = sorted({f.split("/")[0] for f in main})
print(json.dumps({"decision": "block", "reason":
    "Production code changed in %s (%d files) but no test file did. CLAUDE.md: every change comes with tests. Add or "
    "update a test, or say in your reply why none is needed (for example a rename the existing tests cover). This "
    "note comes once for this set of files." % (", ".join(modules), len(main))}))
'
