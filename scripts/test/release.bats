#!/usr/bin/env bats
#
# Tests for scripts/release.sh. Each test builds a throwaway repository with a bare origin.
#

# bats runs each @test in a subshell, so exports in a test are meant to stay local to it.
# shellcheck disable=SC2030,SC2031

setup() {
    RELEASE="${BATS_TEST_DIRNAME}/../release.sh"
    export GIT_CONFIG_GLOBAL=/dev/null
    export GIT_CONFIG_NOSYSTEM=1
    export GIT_AUTHOR_NAME=test GIT_AUTHOR_EMAIL=test@example.com
    export GIT_COMMITTER_NAME=test GIT_COMMITTER_EMAIL=test@example.com

    git init --quiet --bare --initial-branch=main "${BATS_TEST_TMPDIR}/origin.git"
    git init --quiet --initial-branch=main "${BATS_TEST_TMPDIR}/repo"
    cd "${BATS_TEST_TMPDIR}/repo" || return 1
    git remote add origin "${BATS_TEST_TMPDIR}/origin.git"
    git commit --quiet --allow-empty -m "feat: start"
    git push --quiet origin main
}

@test "the first patch release is v0.0.1" {
    run "${RELEASE}" patch

    [ "${status}" -eq 0 ]
    [[ "${output}" == *"tagged v0.0.1"* ]]
    [[ "${output}" == *"git push origin v0.0.1"* ]]
}

@test "minor and major bump from the latest tag" {
    git tag -a v1.4.2 -m old

    run "${RELEASE}" minor
    [[ "${output}" == *"tagged v1.5.0"* ]]

    run "${RELEASE}" major
    [[ "${output}" == *"tagged v2.0.0"* ]]
}

@test "an explicit version must be newer" {
    git tag -a v1.4.2 -m old

    run "${RELEASE}" 1.4.0

    [ "${status}" -ne 0 ]
    [[ "${output}" == *"not newer"* ]]
}

@test "a malformed version is refused" {
    run "${RELEASE}" 1.2

    [ "${status}" -ne 0 ]
    [[ "${output}" == *"is not patch, minor, major or X.Y.Z"* ]]
}

@test "releases happen only on main" {
    git switch --quiet -c develop

    run "${RELEASE}" patch

    [ "${status}" -ne 0 ]
    [[ "${output}" == *"releases are tagged on main"* ]]
}

@test "a dirty tree is refused" {
    touch file

    run "${RELEASE}" patch

    [ "${status}" -ne 0 ]
    [[ "${output}" == *"working tree has changes"* ]]
}

@test "main must equal origin/main" {
    git commit --quiet --allow-empty -m "feat: unpushed"

    run "${RELEASE}" patch

    [ "${status}" -ne 0 ]
    [[ "${output}" == *"pull or push first"* ]]
}

@test "--push pushes the tag to origin" {
    run "${RELEASE}" patch --push

    [ "${status}" -eq 0 ]
    run git --git-dir="${BATS_TEST_TMPDIR}/origin.git" tag --list
    [ "${output}" = "v0.0.1" ]
}
