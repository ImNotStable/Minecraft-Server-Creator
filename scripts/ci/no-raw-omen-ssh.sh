#!/usr/bin/env bash
# ADR 0161: omen is reached only through scripts/omen-ssh.sh (shared lock, gate, backoff); no ssh/scp/rsync of our own.
cd "$(dirname "$0")/../.." || exit 1
hits=$(grep -rnE '\b(ssh|scp|rsync)\b[^|;&]*(192\.168\.0\.99|[ @]omen([ :]|$))' scripts .github --exclude=omen-ssh.sh)
if [[ -n $hits ]]; then
  echo "::error::Raw ssh/scp/rsync to omen; use scripts/omen-ssh.sh (ADR 0161):"; echo "$hits"; exit 1
fi
