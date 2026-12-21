#!/usr/bin/env bash
set -euo pipefail
# Repository-wide non-force fast-forward allocation. A concurrent winner makes
# the stale push non-fast-forward; retry from the actual remote tip.
repo="$(git rev-parse --show-toplevel)"
tmp="$(mktemp -d)"
trap 'git -C "$repo" worktree remove --force "$tmp/counter" 2>/dev/null || true; rm -rf "$tmp"' EXIT
for attempt in {1..8}; do
  git fetch --no-tags origin refs/heads/apk-counter
  if [[ -d "$tmp/counter" ]]; then git worktree remove --force "$tmp/counter"; fi
  git worktree add --detach "$tmp/counter" FETCH_HEAD
  current="$(cat "$tmp/counter/version-code.txt")"
  [[ "$current" =~ ^(0|[1-9][0-9]{0,9})$ ]] && (( current < 2100000000 )) || { echo "Invalid/exhausted version counter" >&2; exit 1; }
  next=$(( current + 1 ))
  printf '%s\n' "$next" > "$tmp/counter/version-code.txt"
  git -C "$tmp/counter" add version-code.txt
  nonce="$(cat /proc/sys/kernel/random/uuid)"
  git -C "$tmp/counter" -c user.name="apk-counter" -c user.email="apk-counter@users.noreply.github.com" commit -m "Reserve APK version $next ($nonce)"
  if git -C "$tmp/counter" push origin HEAD:refs/heads/apk-counter; then
    echo "APK_VERSION_CODE=$next" >> "$GITHUB_ENV"
    exit 0
  fi
  sleep "$attempt"
done
echo "Unable to reserve unique version code" >&2
exit 1
