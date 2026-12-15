#!/usr/bin/env bash
#
# release.sh - Tag a release on main. The tag drives the version: CI builds and publishes it.
#
# Usage: scripts/release.sh <patch|minor|major|X.Y.Z> [--push]
#
# Checks that the branch is main, the tree is clean and main equals origin/main, then creates the
# annotated tag vX.Y.Z. Without --push it prints the push command instead of running it.
#

set -euo pipefail
IFS=$'\n\t'

readonly RELEASE_BRANCH="main"
readonly TAG_PATTERN='v[0-9]*.[0-9]*.[0-9]*'

main() {
    local bump="${1:-}"
    local push="${2:-}"
    local current
    local next

    if [[ -z "${bump}" || "${bump}" == "-h" || "${bump}" == "--help" ]]; then
        usage
        return 1
    fi

    check_branch
    check_clean
    check_up_to_date

    current="$(latest_version)"
    next="$(next_version "${current}" "${bump}")"
    check_newer "${current}" "${next}"

    git tag -a "v${next}" -m "Graft ${next}"
    printf 'tagged v%s (previous v%s)\n' "${next}" "${current}"

    if [[ "${push}" == "--push" ]]; then
        git push origin "v${next}"
    else
        printf 'publish with: git push origin v%s\n' "${next}"
    fi
}

usage() {
    cat <<'EOF' >&2
Usage: scripts/release.sh <patch|minor|major|X.Y.Z> [--push]

Creates the tag vX.Y.Z on main. The Release workflow builds and publishes the APKs:
  Graft-arm64-v8a-vX.Y.Z.apk, Graft-armeabi-v7a-vX.Y.Z.apk, Graft-x86_64-vX.Y.Z.apk,
  Graft-x86-vX.Y.Z.apk, Graft-vX.Y.Z.apk (universal) and SHA256SUMS.
EOF
}

check_branch() {
    local branch

    branch="$(git rev-parse --abbrev-ref HEAD)"
    if [[ "${branch}" != "${RELEASE_BRANCH}" ]]; then
        printf 'error: releases are tagged on %s, not %s; merge develop into main first\n' \
            "${RELEASE_BRANCH}" "${branch}" >&2
        return 1
    fi
}

check_clean() {
    if [[ -n "$(git status --porcelain)" ]]; then
        printf 'error: the working tree has changes; commit or stash them first\n' >&2
        return 1
    fi
}

check_up_to_date() {
    local local_head
    local remote_head

    if ! git fetch --quiet --tags origin "${RELEASE_BRANCH}"; then
        printf 'error: cannot fetch origin/%s; check the network and your credentials\n' "${RELEASE_BRANCH}" >&2
        return 1
    fi

    local_head="$(git rev-parse HEAD)"
    remote_head="$(git rev-parse "origin/${RELEASE_BRANCH}")"

    if [[ "${local_head}" != "${remote_head}" ]]; then
        printf 'error: local %s is not origin/%s; pull or push first\n' "${RELEASE_BRANCH}" "${RELEASE_BRANCH}" >&2
        return 1
    fi
}

latest_version() {
    local tag

    tag="$(git tag --list "${TAG_PATTERN}" --sort=-v:refname | head -n 1)"

    if [[ -z "${tag}" ]]; then
        printf '0.0.0\n'
        return 0
    fi

    printf '%s\n' "${tag#v}"
}

next_version() {
    local current="$1"
    local bump="$2"
    local major
    local minor
    local patch

    IFS=. read -r major minor patch <<<"${current}"

    case "${bump}" in
    major) printf '%s.0.0\n' "$((major + 1))" ;;
    minor) printf '%s.%s.0\n' "${major}" "$((minor + 1))" ;;
    patch) printf '%s.%s.%s\n' "${major}" "${minor}" "$((patch + 1))" ;;
    *) _explicit_version "${bump}" ;;
    esac
}

check_newer() {
    local current="$1"
    local next="$2"
    local highest

    highest="$(printf '%s\n%s\n' "${current}" "${next}" | sort -V | tail -n 1)"

    if [[ "${next}" == "${current}" || "${highest}" != "${next}" ]]; then
        printf 'error: v%s is not newer than the latest release v%s\n' "${next}" "${current}" >&2
        return 1
    fi
}

_explicit_version() {
    local version="${1#v}"

    if [[ ! "${version}" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
        printf 'error: "%s" is not patch, minor, major or X.Y.Z\n' "$1" >&2
        return 1
    fi

    printf '%s\n' "${version}"
}

main "$@"
