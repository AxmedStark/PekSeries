#!/usr/bin/env bash
# Prints what testers see next to a build in App Tester, which shows plain text:
#   bash .github/scripts/qa-notes.sh devDebug
# The changes come from the CHANGELOG.md entry of the version in version.properties.
set -euo pipefail

read_version() {
  sed -n "s/^VERSION_$1=\([0-9][0-9]*\).*/\1/p" version.properties
}

VERSION="$(read_version MAJOR).$(read_version MINOR).$(read_version PATCH)"
CHANGES="$(awk -v heading="## [$VERSION]" '
  /^## / { found = index($0, heading) == 1; next }
  found
' CHANGELOG.md | sed -e 's/^### //' -e 's/\*\*//g' -e 's/`//g')"

echo "$1, tag $GITHUB_REF_NAME, commit ${GITHUB_SHA:0:7}"
if [ -n "$CHANGES" ]; then
  printf '\n%s\n' "$CHANGES"
fi
