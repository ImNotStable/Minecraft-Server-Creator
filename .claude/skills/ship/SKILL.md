---
name: ship
description: Use when a change in this repository is done and needs to leave the session, to finish a branch the house way. Runs the checks that match what changed, reviews the diff with ponytail, commits crediting the Operator, pushes the branch to GitHub with retries, and reports it for mirroring to Gitea, where the pull request lives.
---

# Ship a branch

1. Branch: never `main`. Cloud threads use the branch their session names; others `claude/<topic>`.
2. Checks, narrowest first, then once in full:
   - Each touched module: `./gradlew :<module>:test`. Docs, ADRs, `CLAUDE.md`, build files or anything another
     module's tests read: also `./gradlew :msc-core:repoChecks`.
   - Before the push, `./gradlew build` once. If a test fails, rerun only that test while fixing it.
   - A failure you didn't cause (cloud-only `MainTest` locale banner, a flaky e2e): say so with the failing line, don't
     hide it.
3. Review: `/ponytail-review` on the diff (`git diff --stat origin/main...` first). Fix what it finds that matters.
4. Commit: small commits with clear messages, each crediting the Operator, without changing git config (ADR 0129).
   On his machines (Flux, omen) he is the author:

   ```bash
   git commit --author="ImNotStable <51060503+ImNotStable@users.noreply.github.com>" -m "<what and why>" \
     -m "<attribution lines from the session, if any>"
   ```

   In cloud sessions the commit is signed with Claude's key, so leave `--author` out (GitHub would show it as only
   partly verified) and credit him with a trailer instead:

   ```bash
   git commit -m "<what and why>" \
     -m "Co-Authored-By: ImNotStable <51060503+ImNotStable@users.noreply.github.com>
   <attribution lines from the session, if any>"
   ```

5. Push: `git push -u origin <branch>`; on a network error retry up to 4 times (2 s, 4 s, 8 s, 16 s). Never force-push
   or rewrite history. If the push is rejected because the remote branch moved, merge it (`git fetch origin <branch>
   && git merge --no-edit FETCH_HEAD`) and push again.
6. Report: pull requests live on Gitea (ADR 0063, 0127), and GitHub's are off, so don't open one there. Reply with the
   branch name, the commits (`git log --oneline origin/main..`), what the checks showed, and that it needs mirroring
   to Gitea for the pull request. On the Operator's own machines (the PC or omen) push to the `gitea` remote and open the
   pull request there instead.
