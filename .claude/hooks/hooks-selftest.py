"""Self-check for the repository's Claude Code hooks (ADR 0128). Run: python3 .claude/hooks/hooks-selftest.py
Exits non-zero and names each case that fails. Uses a throwaway git repository for the Stop hook."""
import json, os, subprocess, sys, tempfile

HOOKS = os.path.dirname(os.path.abspath(__file__))
failed = []


def run(script, event, cwd=None, env=None):
    out = subprocess.run(["bash", os.path.join(HOOKS, script)], input=json.dumps(event), capture_output=True,
                         text=True, cwd=cwd, env=env).stdout.strip()
    return json.loads(out) if out else None


def check(name, ok):
    print(("ok   " if ok else "FAIL ") + name)
    if not ok:
        failed.append(name)


# gradle-quiet.sh: a run gets -q; text being written (heredoc, quoted mention) and listings stay as they are.
W = "./" + "gradlew"
quiet = lambda cmd: (run("gradle-quiet.sh", {"tool_name": "PowerShell", "tool_input": {"command": cmd}}) or {}) \
    .get("hookSpecificOutput", {}).get("updatedInput", {}).get("command")
check("quiet: a run gets -q", quiet(W + " build") == W + " -q build")
check("quiet: after cd", quiet("cd x && " + W + " :a:test") == "cd x && " + W + " -q :a:test")
check("quiet: heredoc text untouched", quiet("cat > f <<'EOF'\nrun `" + W + " :a:test`\nEOF") is None)
check("quiet: quoted mention untouched", quiet("echo '`" + W + " build`'") is None)
check("quiet: listing untouched", quiet(W + " tasks") is None)
check("quiet: verbose opt-out", quiet("MSC_GRADLE_VERBOSE=1 " + W + " build") is None)

# tests-check.sh: asks once when production code changed without a test; quiet otherwise.
with tempfile.TemporaryDirectory() as repo:
    git = lambda *a: subprocess.run(["git", "-c", "user.name=t", "-c", "user.email=t@t", *a], cwd=repo,
                                    capture_output=True, check=True)
    git("init", "-q")
    os.makedirs(os.path.join(repo, "msc-core/src/main/java"))
    os.makedirs(os.path.join(repo, "msc-core/src/test/java"))
    write = lambda path: open(os.path.join(repo, path), "a").write("x\n")
    write("README.md")
    git("add", ".")
    git("commit", "-qm", "init")
    env = dict(os.environ, CLAUDE_PROJECT_DIR=repo)
    stop = lambda event=None: run("tests-check.sh", event or {}, cwd=repo, env=env)
    check("tests: no change, no note", stop() is None)
    write("msc-core/src/main/java/A.java")
    first = stop()
    check("tests: main change without test asks", first is not None and first.get("decision") == "block")
    check("tests: asks only once per change set", stop() is None)
    write("msc-core/src/main/java/B.java")
    check("tests: never while a Stop hook continued", stop({"stop_hook_active": True}) is None)
    check("tests: a new change set asks again", stop() is not None)
    write("msc-core/src/main/java/C.java")
    write("msc-core/src/test/java/CTest.java")
    check("tests: a test change is enough", stop() is None)

sys.exit(1 if failed else 0)
