#!/usr/bin/env bash
# Tests for qa-notes.sh. Runs it in a throwaway folder.
set -uo pipefail

SCRIPT="$(cd "$(dirname "$0")" && pwd)/qa-notes.sh"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
FAILED=0

cd "$WORK" || exit 1
printf 'VERSION_MAJOR=1\nVERSION_MINOR=2\nVERSION_PATCH=3\nVERSION_BUILD=0\n' > version.properties
cat > CHANGELOG.md <<'MD'
# Changelog

## [1.2.30] - 2026-01-03
### Added
- **Other Version:** Not this one.

## [1.2.3] - 2026-01-02
### Fixed
- **Whole Sign:** The `icon` shows it all.

### Added
- **Second Thing:** Also new.

## [1.2.2] - 2026-01-01
### Added
- **Old Thing:** Already sent.
MD

expect() { # <name> <wanted> <got>
  if [ "$2" = "$3" ]; then
    echo "ok   $1"
  else
    printf 'FAIL %s\nwanted:\n%s\ngot:\n%s\n' "$1" "$2" "$3"
    FAILED=1
  fi
}

notes() {
  GITHUB_REF_NAME=test-1.2.3.10 GITHUB_SHA=0123456789abcdef bash "$SCRIPT" "$@" 2>&1
}

expect 'shows the build, the tag and only the changes of this version, as plain text' \
  'devDebug, tag test-1.2.3.10, commit 0123456

Fixed
- Whole Sign: The icon shows it all.

Added
- Second Thing: Also new.' "$(notes devDebug)"

sed -i.bak 's/^VERSION_PATCH=.*/VERSION_PATCH=4/' version.properties
expect 'a version without a changelog entry still goes out' \
  'prodDebug, tag test-1.2.3.10, commit 0123456' "$(notes prodDebug)"

exit "$FAILED"
