---
name: minecraft-source
description: Use when writing or fixing code that calls Minecraft's own classes (the Fabric, NeoForge, Forge and vanilla agents, msc-stdlib adapters, protocol ops that touch the world) and you need the real class, method signature or behaviour of the current Minecraft version instead of guessing. Searches and prints the server classes decompiled locally by Loom.
---

# Read Minecraft's own source

Guessing a Minecraft method name or signature costs a failed build and a retry. Read it instead. The script uses the
sources Loom decompiles for `msc-agent-fabric` (Mojang names, the version in `gradle/libs.versions.toml`); the first
call takes about a minute, later calls are instant.

```bash
s=.claude/skills/minecraft-source/mc-source.sh
bash $s find 'ServerLevel|LevelChunk'             # which classes exist, by path
bash $s grep 'void setBlock\(' 'ServerLevel.java'  # where something is declared or used (60 lines max)
bash $s show ServerLevel 400 470                   # lines 400..470 of one class
```

- On Windows Git Bash with no `unzip`, the script falls back to a JDK `jar`, Python or PowerShell; `bash $s doctor` lists what it found.
- Search first, then show a narrow line range; a whole Minecraft class is thousands of lines.
- Paper's API and Minestom are not here (Minestom is its own code base, not Minecraft's): use their Javadoc, or the
  classes in their jars in the Gradle cache (`javap -cp <jar> <class>` prints the signatures).
- This is a local reference only. Never copy Mojang code into the repository or into anything MSC ships (EULA rule in
  `CLAUDE.md`); write your own code against the API you read.
