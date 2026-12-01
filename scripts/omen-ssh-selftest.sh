#!/usr/bin/env bash
# Stubs ssh and the clock: proves the shared options, one master, the 3-in-30-s gate, the 60 s backoff and stop after 5.
set -u
here=$(cd "$(dirname "$0")" && pwd); T=$(mktemp -d); trap 'rm -rf "$T"' EXIT; fail=0
ok() { [ "$2" = "$3" ] || { echo "FAIL $1: want [$2] got [$3]"; fail=1; }; }
cat > "$T/ssh" <<'S'
#!/usr/bin/env bash
echo "$*" >> "$STUB_LOG"
case " $* " in
  *" -O check "*) [ -e "$STUB_DIR/master" ];;
  *" -G "*) echo "controlpath $STUB_DIR/sock";;
  *" -M "*) [ -e "$STUB_DIR/sock" ] && { echo "sock existed at -M" >> "$STUB_DIR/bad"; exit 255; }; touch "$STUB_DIR/sock"; : ;;&
  *" -M "*) n=$(($(cat "$STUB_DIR/fails" 2>/dev/null || echo 0))); [ "$n" -gt 0 ] && { echo $((n-1)) > "$STUB_DIR/fails"; exit 255; }; touch "$STUB_DIR/master";;
  *) :;;
esac
S
chmod +x "$T/ssh"
run() { # name, fails -> sets log, sleeps
  rm -rf "$T/d"; mkdir -p "$T/d"; : > "$T/log"; echo "$2" > "$T/d/fails"
  ( export STUB_LOG="$T/log" STUB_DIR="$T/d" OMEN_SSH_BIN="$T/ssh" OMEN_SSH_DIR="$T/d"; . "$here/omen-ssh.sh"
    clock=1000; : > "$T/sleeps"
    omen_sleep() { echo "$1" >> "$T/sleeps"; clock=$((clock + $1)); }; omen_now() { echo $clock; }
    eval "$3" ); echo $? > "$T/rc"; }
count() { grep -c -- "$1" "$T/log"; }
# 1. three calls: one master (-M), all with the shared options, no sleeping
run reuse 0 'omen_ssh true; omen_ssh true; omen_ssh true'
ok masters 1 "$(count ' -M ')"; ok calls 3 "$(count 'jere@192.168.0.99 true')"
ok opts 3 "$(grep -c 'ControlMaster=auto.*ControlPersist=10m.*cm-omen-%C.*true' "$T/log")"
ok strict 0 "$(grep -c 'StrictHostKeyChecking=no\|accept-new' "$T/log")"
ok nosleep 0 "$(wc -l < "$T/sleeps")"
# 2. two failures then success: backoff of 60 s twice
run retry 2 'omen_ssh true'
ok retry-rc 0 "$(cat "$T/rc")"; ok backoff "60 60" "$(tr '\n' ' ' < "$T/sleeps" | sed 's/ *$//')"
# 3. permanent failure: exactly 5 tries, 4 waits of 60 s, non-zero exit
run stop 99 'omen_ssh true'
ok stop-tries 5 "$(count ' -M ')"; ok stop-rc 255 "$(cat "$T/rc")"; ok stop-waits 4 "$(grep -c '^60$' "$T/sleeps")"
ok never-ran 0 "$(count 'jere@192.168.0.99 true')"
# 4. gate: with no master and 3 stamps inside 30 s the 4th new connection waits out the window
run gate 0 'for i in 1 2 3; do echo $((clock-1)) >> "$OMEN_SSH_DIR/cm-omen.stamps"; done; omen_ssh true'
ok gate-wait 30 "$(cat "$T/sleeps")"
# 5. lock: live pid waits, dead pid is taken over, fresh pid-less dir is not, old pid-less dir is, stale socket removed, no trap leak
L='$OMEN_SSH_DIR/cm-omen.lock'; W='omen_sleep() { echo "$1" >> "$T/sleeps"; '
sleep 600 & live=$!; dead=$(bash -c 'echo $$')
run live 0 "mkdir $L; echo $live > $L/pid; $W kill $live; sleep 0.3; }; omen_ssh true"
ok live-waits 1 "$(wc -l < "$T/sleeps")"
run dead 0 "mkdir $L; echo $dead > $L/pid; omen_ssh true"
ok dead-taken 0 "$(wc -l < "$T/sleeps")"
run fresh 0 "mkdir $L; $W rmdir $L; }; omen_ssh true"
ok fresh-pidless-waits 1 "$(wc -l < "$T/sleeps")"
run old 0 "mkdir $L; touch -d '1 minute ago' $L; omen_ssh true"
ok old-pidless-taken 0 "$(wc -l < "$T/sleeps")"
run sock 0 'touch "$OMEN_SSH_DIR/sock"; omen_ssh true'
ok stale-sock "" "$(cat "$T/d/bad" 2>/dev/null)"
run trap 0 'omen_ssh true; trap -p RETURN | wc -l'
ok unlocked no "$([ -e "$T/d/cm-omen.lock" ] && echo yes || echo no)"
( export OMEN_SSH_BIN="$T/ssh" OMEN_SSH_DIR="$T/d2" STUB_LOG="$T/log" STUB_DIR="$T/d"; . "$here/omen-ssh.sh"; omen_ssh_up; trap -p RETURN | wc -l ) > "$T/trapout"
ok no-trap-leak 0 "$(tail -1 "$T/trapout")"
kill $live 2>/dev/null
[ $fail = 0 ] && echo "omen-ssh selftest ok"; exit $fail
