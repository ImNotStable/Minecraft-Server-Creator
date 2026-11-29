---
paths:
  - "msc-agent-*/**"
  - "msc-protocol/**"
---

# Agents and the protocol

- The core-to-agent contract is `msc-protocol` (`Ops`, `Events`, messages), described in `msc-docs/docs/protocol.md`.
  A new operation goes in `Ops`, the protocol doc and every agent that can answer it; an agent answers what it can't do
  with `OpException` (see "Writing an agent" in protocol.md).
- `msc-agent-common` holds the platform-neutral half. `msc-agent-vanilla` is a source folder the Fabric, NeoForge and
  Forge agents compile in (ADR 0027): code there must build on all three.
- Handlers run on virtual threads and must hand world access to the server's main thread.
- Never ship Mojang code or assets. To read Minecraft's own classes while working, use the `minecraft-source` skill
  (Loom decompiles them locally into `.gradle/`, which git ignores); never copy them into the repository.
