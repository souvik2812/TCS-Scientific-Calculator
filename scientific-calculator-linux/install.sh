#!/usr/bin/env bash
set -e
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APP_DIR="$HOME/.local/share/tcs-scientific-calculator"
BIN_DIR="$HOME/.local/bin"
DESKTOP_DIR="$HOME/.local/share/applications"

echo "Installing TCS Scientific Calculator for Ubuntu/Kali..."
mkdir -p "$APP_DIR/assets" "$BIN_DIR" "$DESKTOP_DIR"

cp "$SCRIPT_DIR/app.py" "$APP_DIR/"
cp "$SCRIPT_DIR/calculator_engine.py" "$APP_DIR/"
cp "$SCRIPT_DIR/assets/Sprite.png" "$APP_DIR/assets/"
cp "$SCRIPT_DIR/assets/app-icon.png" "$APP_DIR/assets/"

cat > "$BIN_DIR/tcs-scientific-calculator" <<EOF
#!/usr/bin/env bash
exec python3 "$APP_DIR/app.py" "\$@"
EOF
chmod +x "$BIN_DIR/tcs-scientific-calculator"

cat > "$DESKTOP_DIR/tcs-scientific-calculator.desktop" <<EOF
[Desktop Entry]
Version=1.0
Type=Application
Name=TCS Scientific Calculator
Comment=Scientific Calculator (Ubuntu / Kali Linux Desktop Port)
Exec=$BIN_DIR/tcs-scientific-calculator
Icon=$APP_DIR/assets/app-icon.png
Terminal=false
Categories=Utility;Calculator;Science;
EOF
chmod +x "$DESKTOP_DIR/tcs-scientific-calculator.desktop"

if command -v update-desktop-database >/dev/null 2>&1; then
    update-desktop-database "$DESKTOP_DIR" || true
fi

echo "Done! Launch from your app menu ('TCS Scientific Calculator') or run: $BIN_DIR/tcs-scientific-calculator"
