#!/usr/bin/env bash
set -e
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

if ! command -v python3 >/dev/null 2>&1; then
    echo "python3 is required. Install with: sudo apt update && sudo apt install -y python3 python3-tk"
    exit 1
fi

if ! python3 -c "import tkinter" >/dev/null 2>&1; then
    echo "python3-tk is not installed."
    echo "Run: sudo apt update && sudo apt install -y python3-tk python3-pil python3-pil.imagetk"
    exit 1
fi

exec python3 "$SCRIPT_DIR/app.py" "$@"
