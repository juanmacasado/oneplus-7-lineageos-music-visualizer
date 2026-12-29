#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
# Prints "stable" for vX.Y.Z and "prerelease" for vX.Y.Z-alpha.N, -beta.N and -rc.N; fails for
# anything else.
set -euo pipefail
tag=${1:?Pass the Git release tag}
number='(0|[1-9][0-9]*)'
if [[ "$tag" =~ ^v$number\.$number\.$number$ ]]; then
    printf 'stable\n'
elif [[ "$tag" =~ ^v$number\.$number\.$number-(alpha|beta|rc)\.$number$ ]]; then
    printf 'prerelease\n'
else
    printf 'Not a release tag: %s\n' "$tag" >&2
    exit 1
fi
