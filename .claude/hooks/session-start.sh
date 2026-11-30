#!/bin/bash
# Prepares a Claude Code cloud session for this repository (ADR 0038): JDK 25, the Maven Central mirror, a warm
# Gradle cache, and the token-saving tools (agent-tools.sh, ADR 0116). Does nothing outside the cloud
# (CLAUDE_CODE_REMOTE != true), so it is harmless on the PC.
#
# Each step is skipped when already done, so a cached container starts in about a second. The Gradle warm-up runs
# only when a file that decides the dependencies changed since it last succeeded.
set -euo pipefail

if [ "${CLAUDE_CODE_REMOTE:-}" != "true" ]; then
  exit 0
fi

cd "${CLAUDE_PROJECT_DIR:-$(dirname "$0")/../..}"

jdk="${MSC_JDK_HOME:-/opt/jdk25}"
gradle_home="${GRADLE_USER_HOME:-$HOME/.gradle}"

# 1. JDK 25 (Corretto), checked against Amazon's published sha256.
if ! "$jdk/bin/java" -version 2>&1 | grep -q 'version "25'; then
  case "$(uname -m)" in
    x86_64) arch=x64 ;;
    aarch64 | arm64) arch=aarch64 ;;
    *) echo "session-start: no Corretto 25 build for $(uname -m)" >&2; exit 1 ;;
  esac
  name="amazon-corretto-25-$arch-linux-jdk.tar.gz"
  tmp="$(mktemp -d)"
  curl -fsSL --retry 4 -o "$tmp/$name" "https://corretto.aws/downloads/latest/$name"
  want="$(curl -fsSL --retry 4 "https://corretto.aws/downloads/latest_sha256/$name")"
  echo "$want  $tmp/$name" | sha256sum --check --status || { echo "session-start: JDK checksum mismatch" >&2; exit 1; }
  rm -rf "$jdk.part" && mkdir -p "$jdk.part"
  tar -xzf "$tmp/$name" -C "$jdk.part" --strip-components=1
  rm -rf "$jdk" && mv "$jdk.part" "$jdk" && rm -rf "$tmp"
fi

# 2. Gradle finds that JDK for the daemon and the toolchains (gradle/gradle-daemon-jvm.properties asks for 25).
mkdir -p "$gradle_home/init.d"
props="$gradle_home/gradle.properties"
if ! grep -qs "^org.gradle.java.installations.paths=.*$jdk" "$props"; then
  grep -vs '^org.gradle.java.installations.paths=' "$props" > "$props.part" || true
  echo "org.gradle.java.installations.paths=$jdk" >> "$props.part"
  mv "$props.part" "$props"
fi

# 3. Maven Central answers the cloud's shared address with 429s; Google's mirror of it does not.
cp .claude/hooks/maven-central-mirror.gradle "$gradle_home/init.d/msc-maven-central-mirror.gradle"

# 3b. graphify, ponytail, Serena's settings and the user-level hooks (ADR 0116, 0120). Before the Gradle warm-up, so a
#     failing warm-up cannot skip them; after the JDK, which Serena's Gradle import runs on.
MSC_JDK_HOME="$jdk" bash .claude/hooks/agent-tools.sh

if [ -n "${CLAUDE_ENV_FILE:-}" ]; then
  echo "export JAVA_HOME=$jdk" >> "$CLAUDE_ENV_FILE"
  echo "export PATH=$jdk/bin:\$PATH" >> "$CLAUDE_ENV_FILE"
  # graphify in its own venv (omen: no uv, PEP 668) must win over any other graphify on the session PATH.
  if [ -x "$HOME/.venvs/graphify/bin/graphify" ]; then
    echo "export PATH=$HOME/.venvs/graphify/bin:\$PATH" >> "$CLAUDE_ENV_FILE"
  fi
fi

# 4. Warm Gradle: every dependency, the Gradle distribution, Loom's and ModDevGradle's/ForgeGradle's Minecraft setup
#    (minutes on a cold machine) and the build cache. Skipped while the files that decide them are unchanged.
hashes="$gradle_home/msc-session-start.sha256"
inputs() {
  # Paths relative to the repository, sorted, so the hash file is the same wherever the checkout is.
  find .claude/hooks gradle build-logic -type f -not -path '*/build/*' -not -path '*/.gradle/*'
  find . -maxdepth 2 -name '*.gradle.kts' -not -path './build-logic/*'
  echo gradle.properties
}
warm() {
  rm -f "$hashes"
  JAVA_HOME="$jdk" ./gradlew --quiet --console=plain testClasses
  inputs | sort | xargs sha256sum > "$hashes"
}
# MSC_GRADLE_WARMUP=background (the environment's setup script, ADR 0116) lets the session start while Gradle warms;
# a build started meanwhile waits for the same daemon and caches instead of downloading twice.
if ! sha256sum --check --status "$hashes" 2>/dev/null; then
  # Output goes to a log, never to the session: hook output lands in Claude's context (NeoForge alone prints ~3 KB).
  if [ "${MSC_GRADLE_WARMUP:-}" = "background" ]; then
    (warm > "$gradle_home/msc-warmup.log" 2>&1 &)
  elif ! warm > "$gradle_home/msc-warmup.log" 2>&1; then
    echo "session-start: Gradle warm-up failed, last lines of $gradle_home/msc-warmup.log:" >&2
    grep -v '^Picked up ' "$gradle_home/msc-warmup.log" | tail -n 15 >&2
    exit 1
  fi
fi
