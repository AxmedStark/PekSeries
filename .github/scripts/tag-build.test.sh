#!/usr/bin/env bash
# Tests for tag-build.sh. Runs it in a throwaway folder.
set -uo pipefail

SCRIPT="$(cd "$(dirname "$0")" && pwd)/tag-build.sh"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
FAILED=0

cd "$WORK" || exit 1
printf 'VERSION_MAJOR=1\nVERSION_MINOR=2\nVERSION_PATCH=3\nVERSION_BUILD=0\n' > version.properties

# expect <name> <wanted exit> <wanted text> <kind> <tag>
expect() {
  local output code
  output="$(GITHUB_REF_NAME="$5" bash "$SCRIPT" "$4" 2>&1)"
  code=$?
  if [ "$code" = "$2" ] && { [ "$output" = "$3" ] || { [ "$2" != 0 ] && grep -qF -- "$3" <<< "$output"; }; }; then
    echo "ok   $1"
  else
    echo "FAIL $1 (exit $code, wanted $2 and '$3')"
    echo "$output"
    FAILED=1
  fi
}

expect 'a test tag gives its build number' 0 10 test test-1.2.3.10
expect 'a release tag gives its build number' 0 7 rel rel-1.2.3.7
expect 'the highest number is 999' 0 999 test test-1.2.3.999
expect 'a tag for another version is refused' 1 'does not match' test test-1.2.4.10
expect 'dots are only dots' 1 'does not match' test test-1x2x3.10
expect 'a test tag is no release' 1 'does not match' rel test-1.2.3.10
expect 'a tag without a build number is refused' 1 'does not match' test test-1.2.3
expect 'text after the number is refused' 1 'from 1 to 999' test test-1.2.3.10-2
expect 'a number over 999 would run into the next version' 1 'from 1 to 999' test test-1.2.3.1000
expect 'build 0 is refused' 1 'from 1 to 999' test test-1.2.3.0
expect 'a leading zero is refused' 1 'from 1 to 999' test test-1.2.3.010

exit "$FAILED"
