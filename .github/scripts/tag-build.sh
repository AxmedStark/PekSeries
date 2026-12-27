#!/usr/bin/env bash
# Prints the build number of the pushed tag, 10 for test-1.11.83.10:
#   bash .github/scripts/tag-build.sh test
#   bash .github/scripts/tag-build.sh rel
# Refuses a tag that does not carry the version in version.properties.
set -euo pipefail

fail() {
  echo "::error::$1" >&2
  exit 1
}

read_version() {
  sed -n "s/^VERSION_$1=\([0-9][0-9]*\).*/\1/p" version.properties
}

PREFIX="$1-$(read_version MAJOR).$(read_version MINOR).$(read_version PATCH)."
BUILD="${GITHUB_REF_NAME#"$PREFIX"}"

if [ "$BUILD" = "$GITHUB_REF_NAME" ]; then
  fail "Tag $GITHUB_REF_NAME does not match version.properties. It must be ${PREFIX}<build number>."
fi
# From 1000 on, versionCode would run into the next version.
if ! [[ "$BUILD" =~ ^[1-9][0-9]{0,2}$ ]]; then
  fail "The build number must be from 1 to 999, not '$BUILD'."
fi
echo "$BUILD"
