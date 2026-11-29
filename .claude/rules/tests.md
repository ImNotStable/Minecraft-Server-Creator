---
paths:
  - "msc-*/src/test/**"
  - "build-logic/src/test/**"
---

# Tests

- JUnit 6 + AssertJ. One behaviour per test, named for it (`flagsAnUnmarkedSupersededAdr`). Parameterized tests list
  the cases a check must flag and the ones it must accept.
- Files outside the module only through `RepoFiles` (backed by `msc.repo-inputs`); reading them by path fails
  `RepoInputsTest`.
- While working, run one class: `./gradlew :<module>:test --tests '*ClassName*'` (repo-wide checks:
  `./gradlew :msc-core:repoChecks --tests '*Name*'`). The full build runs once, at the end.
- Assertion messages say what to fix, because an agent reads them before the code: `.as("ADRs with no row in
  decisions.md: add a row that links adr/<file>")`.
