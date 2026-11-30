# ADR 0129: Signed agent commits

Status: accepted, 2026-11-29. Decided by Claude; the Operator asked for agent commits to be GPG-signed.

## Context

Agent commits are authored as `ImNotStable <51060503+ImNotStable@users.noreply.github.com>` (set per commit with
`--author`) and come from three places. GitHub marks a commit Verified when the signing key is on the committer's
account and one of the key's identities matches the committer email. A survey of the last 300 commits on `main` and
the `claude/*` branches found:

| Where | Committer | Signed today | GitHub |
|-------|-----------|--------------|--------|
| Cloud threads | `Claude <noreply@anthropic.com>` | SSH, by the Claude Code environment (`gpg.format ssh`, `commit.gpgsign true`, since 2026-11-25) | Verified |
| Flux (Windows, Remote Control) | `ImNotStable` noreply | PGP, the Operator's key `A99D2233AACFCA6F` (GnuPG, no passphrase) | Unverified, `bad_email`: the key's only identity is his personal email |
| omen (`jere`) | `Claude <claude@localhost>` | No; no signing key, no signing config | Unsigned |
| Gitea web merges | The Operator's Gitea account | No | Unsigned |

## Decision

1. **Cloud: nothing to change.** The environment already signs and GitHub verifies it. Keep the committer the
   environment sets; only the author is overridden.
   With vigilant mode on the Operator's GitHub account, a cloud commit authored as ImNotStable shows as "Partially
   verified": the signer (Claude) is not the author. So, at the Operator's request (2026-11-29), **cloud commits no longer
   pass `--author`**: author and committer stay `Claude <noreply@anthropic.com>`, and he is credited with a
   `Co-Authored-By: ImNotStable <51060503+ImNotStable@users.noreply.github.com>` trailer. Flux and omen commits keep
   him as author, since they are signed with keys on his account.
2. **Flux: keep the Operator's key, add the noreply identity.** `gpg --quick-add-uid <fpr> "ImNotStable
   <51060503+ImNotStable@users.noreply.github.com>"`, then re-upload the public key to GitHub (and Gitea). The private
   key never leaves Flux. Using the noreply address also keeps his personal email out of new commits (ADR 0125).
3. **omen: its own SSH key signs**, `~/.ssh/id_ed25519` for `jere` (already there, used for SSH; a new key only if it
   has a passphrase), not a copy of the Operator's key: a key per machine can be revoked alone, and SSH signing needs no
   gpg-agent on a headless server. Global git config
   for `jere`: `gpg.format ssh`, `user.signingkey`, `commit.gpgsign true`,
   and the committer set to `ImNotStable` noreply (it was `Claude <claude@localhost>`, which no GitHub account owns).
   The public key goes on GitHub as a Signing key (and on Gitea).
4. **Never move a private key** into the cloud, the repository or project files.
5. **Out of scope:** Gitea web merges. Signing them needs a Gitea instance key (`[repository.signing]` in
   `app.ini`, admin access); a later ADR can take it up if the Operator wants merge commits verified too.

## Consequences

- Steps 2 and 3 change the Operator's key and machine config, which auto mode will not do without his typed approval;
  until then Flux commits stay signed but Unverified and omen commits stay unsigned.
- A lost or leaked machine key is revoked by deleting it from GitHub and Gitea, without touching the others.
