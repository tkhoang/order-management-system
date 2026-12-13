#!/usr/bin/env bash
# Fails if a test file that already exists on the base branch is modified, renamed or deleted.
# Only additions are allowed. Usage: check-test-immutability.sh <base-ref>
set -euo pipefail

base_ref="${1:?usage: $0 <base-ref>}"
protected_paths=("src/test/kotlin")

changes=$(git diff --name-status --diff-filter=MDR "${base_ref}...HEAD" -- "${protected_paths[@]}")

if [[ -n "${changes}" ]]; then
  echo "::error::Existing tests must not be modified, renamed or deleted (add new tests instead):"
  echo "${changes}"
  echo "If this change is intentional, the project owner can add the 'test-change-approved' label to the PR."
  exit 1
fi

echo "OK: no existing test was modified."
