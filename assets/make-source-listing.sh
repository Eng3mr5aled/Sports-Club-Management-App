#!/bin/sh
# Builds assets/ClubPulseApp-current-version.txt: every Java source in src/ written into one
# text file, in package order, each file under its own banner. Rerun this after changing the code.
# Usage: sh assets/make-source-listing.sh   (from the project root, or from anywhere)
set -e
cd "$(dirname "$0")/.."
out="assets/ClubPulseApp-current-version.txt"
files=$(find src -name '*.java' | sort)
count=$(printf '%s\n' "$files" | wc -l | tr -d ' ')
total=$(cat $files | wc -l | tr -d ' ')
commit=$(git rev-parse --short HEAD 2>/dev/null || echo "no git")
branch=$(git rev-parse --abbrev-ref HEAD 2>/dev/null || echo "no git")

{
  printf '======================================================================\n'
  printf '  ClubPulse - current app version, single-file source listing\n'
  printf '======================================================================\n\n'
  printf '  App        ClubPulse (JavaFX GUI, Part 2) + the Part 1 model in src/clubhub\n'
  printf '  Sources    %s files, %s lines, all of src/\n' "$count" "$total"
  printf '  Git        %s (branch %s)\n' "$commit" "$branch"
  printf '  Generated  %s by assets/make-source-listing.sh\n' "$(date '+%d %b %Y')"
  printf '  Run it     mvn javafx:run     (main class clubpulse.Main)\n\n'
  printf '  This file replaces OldClubPulseApp-simple-version.txt, which was the one-file\n'
  printf '  prototype of the whole app. The app is now split into the files listed below.\n\n'
  printf '  CONTENTS\n'
  printf '  --------\n'
  i=0
  for f in $files; do
    i=$((i+1))
    printf '  %3d. %-48s %4d lines\n' "$i" "$f" "$(wc -l < "$f" | tr -d ' ')"
  done
  i=0
  for f in $files; do
    i=$((i+1))
    printf '\n\n'
    printf '======================================================================\n'
    printf '  FILE %d of %d   %s\n' "$i" "$count" "$f"
    printf '======================================================================\n\n'
    cat "$f"
    printf '\n'
  done
} > "$out"
echo "wrote $out ($(wc -l < "$out" | tr -d ' ') lines)"
