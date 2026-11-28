---
paths:
  - "build-logic/**"
  - "gradle/**"
  - "settings.gradle.kts"
  - "gradle.properties"
  - "**/build.gradle.kts"
  - "THIRD-PARTY-NOTICES.md"
---

# Build files (shared: every module depends on them)

- Versions live only in `gradle/libs.versions.toml`; build scripts use `libs.*`, never a literal version.
- A new library needs a catalog entry and a row in `THIRD-PARTY-NOTICES.md` (license, where it ends up); the license
  must be compatible with Apache-2.0. `LicenseNoticesTest` checks the rows.
- Shared setup goes in a convention plugin in `build-logic/src/main/kotlin/` (`msc.java-conventions`,
  `msc.application-conventions`, `msc.previous-protocol`, `msc.repo-inputs`, `msc.stdlib-conventions`,
  `msc.stdlib-vanilla`), not copied into module scripts.
- A test that reads files outside its own module declares them with `msc.repo-inputs` (`repoInputs.set(...)`), so they
  are task inputs. A repository-wide set goes on its own Test task (`repoInputs.on(task).set(...)`, like msc-core's
  `repoChecks`), so an edit elsewhere doesn't rerun a whole suite.
- Change shared files only when the task needs it, in their own commit, after checking open branches for a conflicting
  change (`git log --oneline origin/main..origin/<branch> -- <file>`).
- Keep the configuration cache working: no `project` access at execution time, providers instead of eager values.
