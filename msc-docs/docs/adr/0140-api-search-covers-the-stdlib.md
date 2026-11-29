# ADR 0140: api_search and api_class cover the workspace's msc-stdlib

Status: accepted, 2026-11-29. Decided by Claude, from Ryan's proposal 8/10, within the from-scratch rule (ADR 0106):
the index lists what the shipped jars contain and generates nothing.

## Context

- `api_search` and `api_class` indexed only the platform's jars from the Gradle cache. The stdlib shipped in a
  scaffolded project (`libs/repo/`, ADR 0066) was found only by reading `libs/stdlib/API.md`, a long file the AI read
  whole.

## Decision

1. **The index adds the workspace's stdlib jars.** `ApiTools` indexes every `*.jar` under `<workspace>/libs/repo`,
   except `-sources` and `-javadoc` jars, beside the platform jars. They count in the rebuild check (path and
   modification time), so a refreshed stdlib is picked up. A workspace without `libs/repo` indexes as before. When an
   artifact has several `<version>/` folders (an upgrade left the old one), only the newest is indexed, compared with
   `VersionOrder` (so `1.10` beats `1.9`), so no name shows twice.
2. **Template `CLAUDE.md` files say "look it up with `api_search`"**, naming `libs/stdlib/API.md` only as the full list.

## Consequences

- One lookup tool answers for the platform and the stdlib; no new tool or option.
- The stdlib's classes show in `msc_status` as extra jars, and in a platform search for a matching name (the stdlib
  packages are distinct, so a clash is unlikely).
- The stdlib's own `*Event` types are judged by the platform's event rule (`ApiIndex.EVENT_RULES`), not a rule of
  their own, so `events=true` may list them or miss them depending on the platform.
