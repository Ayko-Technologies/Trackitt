#!/usr/bin/env bash
# Renders the link-preview images with headless Chromium. Run from website/.
set -euo pipefail
cd "$(dirname "$0")/.."
render() {
  chromium --headless=new --disable-gpu --hide-scrollbars --no-first-run --allow-file-access-from-files \
    --user-data-dir="$(mktemp -d)" --force-device-scale-factor=1 --virtual-time-budget=3000 \
    --window-size=1200,630 --screenshot="$2" "file://$PWD/scripts/og.html$1" >/dev/null 2>&1
}
render "" public/og.png
render "#gh" public/og-gh.png
ls -l public/og.png public/og-gh.png
