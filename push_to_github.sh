#!/usr/bin/env bash
set -euo pipefail

# One-command GitHub push & Release v1.1.0 uploader for Studios (Termux / Linux)
# Prerequisites: pkg install git gh unzip && gh auth login

REPO_NAME="${1:-Studios}"
APK_ZIP="${2:-/sdcard/Download/Studios_1.1.0_APK.zip}"

if ! command -v gh >/dev/null 2>&1; then
  echo "Installing GitHub CLI (gh)..."
  pkg install -y gh git unzip
fi

if ! gh auth status >/dev/null 2>&1; then
  echo "Please sign in to GitHub first:"
  gh auth login
fi

GH_USER="$(gh api user -q .login)"
echo "Authenticated as: $GH_USER"

# Create repo if it doesn't exist yet
if ! gh repo view "$GH_USER/$REPO_NAME" >/dev/null 2>&1; then
  gh repo create "$REPO_NAME" --public \
    --description "A refined Liquid Glass Android music client with real-time on-device DSP chord detection, Xiaomi Hyper Island live lyrics, iOS 26 HUDs, and Playlist Poster Studio."
fi

# Initialize clean git repo & push all source files
rm -rf .git
git init -b main
git add -A
git commit -m "Initial release: Studios v1.1.0 (Liquid Glass, Hyper Island, Local DSP Chords, Replay & Rewrap)"
git remote add origin "https://github.com/$GH_USER/$REPO_NAME.git"
gh auth setup-git
git push -u origin main --force

# Extract Studios_1.1.0.apk if provided and publish GitHub Release v27
APK_FILE=""
if [ -f "Studios_1.1.0.apk" ]; then
  APK_FILE="Studios_1.1.0.apk"
elif [ -f "$APK_ZIP" ]; then
  unzip -o "$APK_ZIP" Studios_1.1.0.apk -d /tmp/studios_rel
  APK_FILE="/tmp/studios_rel/Studios_1.1.0.apk"
fi

if [ -n "$APK_FILE" ] && [ -f "$APK_FILE" ]; then
  gh release create v1.1.0 "$APK_FILE" \
    --repo "$GH_USER/$REPO_NAME" \
    --title "Studios 1.1.0" \
    --notes-file RELEASE_NOTES_1.1.0.md
  echo "Done! Repo & Release v1.1.0 live at: https://github.com/$GH_USER/$REPO_NAME/releases/tag/v1.1.0"
else
  echo "Source code pushed to https://github.com/$GH_USER/$REPO_NAME"
  echo "Tip: Put Studios_1.1.0_APK.zip in /sdcard/Download and re-run to attach Studios_1.1.0.apk to Release v27."
fi
