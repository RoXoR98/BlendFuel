#!/usr/bin/env bash
set -euo pipefail

echo "Scanning repository for potential secrets, keystores, and local paths..."

FOUND=0

# Check for tracked forbidden file types
if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  BAD_FILES=$(git ls-files | grep -E '\.(keystore|jks|env|pem|p12)$|local\.properties$' || true)
  if [[ -n "$BAD_FILES" ]]; then
    echo "ERROR: Forbidden files tracked in git:"
    echo "$BAD_FILES"
    FOUND=1
  fi
fi

# Check content patterns (exclude this script and docs mentioning policies)
PATTERN='(AIza[0-9A-Za-z\-_]{35}|ghp_[0-9A-Za-z]{36}|AKIA[0-9A-Z]{16}|BEGIN (RSA |EC |OPENSSH )?PRIVATE KEY|/home/antigravity|/Users/[A-Za-z0-9._-]+|C:\\\\Users\\\\)'
MATCHES=$(git grep -nE "$PATTERN" -- ':!scripts/check_secrets.sh' ':!docs/' ':!THIRD_PARTY_NOTICES.md' || true)
if [[ -n "$MATCHES" ]]; then
  echo "ERROR: Potential secret or local absolute path detected:"
  echo "$MATCHES"
  FOUND=1
fi

if [[ "$FOUND" -ne 0 ]]; then
  echo "FAIL: Resolve findings before committing or publishing."
  exit 1
fi

echo "PASS: No secrets, keystores, or local paths detected."
