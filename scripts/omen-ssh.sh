#!/usr/bin/env bash
# Source this; every ssh from Flux to omen goes through omen_ssh (ADR 0161). omen's ufw rate-limits port 22 (6 new
# connections in 30 s per source; every retry keeps the block alive), so we reuse ONE multiplexed connection, open
# at most 3 new ones in 30 s behind one lock, and back off 60 s between tries, 5 tries at most.
#   omen_ssh <ssh args...>   e.g. omen_ssh bash -s -- "$@" <<'EOF' ... ; stdin and exit code pass through.
#   omen_ssh_up              opens the master (also called by omen_ssh); returns non-zero after 5 failed tries.
# Test hooks: OMEN_SSH_BIN (the ssh command), OMEN_SSH_DIR (control socket, lock, stamps), omen_sleep and omen_now.
OMEN_SSH_TARGET=${OMEN_SSH_TARGET:-jere@192.168.0.99}
OMEN_SSH_BIN=${OMEN_SSH_BIN:-ssh}
OMEN_SSH_DIR=${OMEN_SSH_DIR:-$HOME/.ssh}
OMEN_SSH_TRIES=5; OMEN_SSH_BACKOFF=60; OMEN_SSH_BURST=3; OMEN_SSH_WINDOW=30
omen_sleep() { sleep "$1"; }
omen_now() { date +%s; }
# Never accepts or changes a host key (ADR 0159): StrictHostKeyChecking=yes.
omen_opts() { printf '%s\n' -o BatchMode=yes -o StrictHostKeyChecking=yes -o ConnectTimeout=10 -o ControlMaster=auto \
  -o ControlPersist=10m -o "ControlPath=$OMEN_SSH_DIR/cm-omen-%C"; }
omen_master_alive() { # local socket check, opens no network connection
  local o; mapfile -t o < <(omen_opts); "$OMEN_SSH_BIN" "${o[@]}" -O check "$OMEN_SSH_TARGET" >/dev/null 2>&1; }
omen_lock() { # one lock for all scripts; a lock whose owner died is taken over
  local l=$OMEN_SSH_DIR/cm-omen.lock p m
  until mkdir "$l" 2>/dev/null; do
    p=$(cat "$l/pid" 2>/dev/null)
    if [ -n "$p" ]; then kill -0 "$p" 2>/dev/null || { rm -rf "$l"; continue; }
    else # no pid yet: the owner is between mkdir and its pid write; only an old, pid-less dir is abandoned
      m=$(stat -c %Y "$l" 2>/dev/null) || continue
      [ $(($(date +%s) - m)) -gt 5 ] && { rm -rf "$l"; continue; }
    fi
    omen_sleep 1
  done
  echo $$ > "$l/pid"
}
omen_unlock() { rm -rf "$OMEN_SSH_DIR/cm-omen.lock"; }
omen_sock() { local o; mapfile -t o < <(omen_opts); "$OMEN_SSH_BIN" "${o[@]}" -G "$OMEN_SSH_TARGET" 2>/dev/null | awk '/^controlpath /{print $2}'; }
omen_gate() { # call holding the lock: wait until fewer than BURST new connections in the last WINDOW s, then stamp one
  local f=$OMEN_SSH_DIR/cm-omen.stamps now recent oldest
  while :; do
    now=$(omen_now); touch "$f"
    recent=$(awk -v n="$now" -v w="$OMEN_SSH_WINDOW" 'n-$1<w' "$f")
    [ -z "$recent" ] && break
    [ "$(printf '%s\n' "$recent" | wc -l)" -lt "$OMEN_SSH_BURST" ] && break
    oldest=$(printf '%s\n' "$recent" | sort -n | head -1)
    omen_sleep $((OMEN_SSH_WINDOW - (now - oldest) + 1))
  done
  echo "$now" >> "$f"
  awk -v n="$now" 'n-$1<3600' "$f" > "$f.tmp" && mv "$f.tmp" "$f"
}
omen_ssh_up() {
  local o try=1 rc=0 sock; mkdir -p "$OMEN_SSH_DIR"; mapfile -t o < <(omen_opts)
  omen_master_alive && return 0
  omen_lock # unlocked explicitly, no RETURN trap: a trap would leak into the sourcing shell
  while ! omen_master_alive; do
    sock=$(omen_sock); [ -n "$sock" ] && rm -f "$sock" # a dead master (reboot, kill) leaves a socket that blocks -M
    omen_gate
    "$OMEN_SSH_BIN" "${o[@]}" -M -N -f "$OMEN_SSH_TARGET" && break
    if [ "$try" -ge "$OMEN_SSH_TRIES" ]; then
      echo "omen_ssh: $OMEN_SSH_TRIES tries failed; stop all SSH to omen for 60 s, then ONE try (ADR 0161). Port 3000 answering while 22 does not means we tripped the limit." >&2
      rc=255; break
    fi
    echo "omen_ssh: try $try failed, waiting ${OMEN_SSH_BACKOFF}s" >&2
    omen_sleep "$OMEN_SSH_BACKOFF"; try=$((try + 1))
  done
  omen_unlock; return $rc
}
omen_ssh() {
  local o; omen_ssh_up || return $?
  mapfile -t o < <(omen_opts); "$OMEN_SSH_BIN" "${o[@]}" "$OMEN_SSH_TARGET" "$@"
}
