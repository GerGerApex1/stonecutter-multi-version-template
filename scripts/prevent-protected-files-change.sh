#!/usr/bin/env bash

STAGED=$(git diff --cached --name-only)

if echo "$STAGED" | grep -Eq '(^|/)\.sc_active_version$'; then
	echo "Attempted to modify a protected file: .sc_active_version"
	echo ".sc_active_version is managed by Stonecutter."
	echo "Reset Stonecutter active version to match the VCS version before committing!"
	echo "If intentional, use: git commit --no-verify"
	exit 1
fi

exit 0
