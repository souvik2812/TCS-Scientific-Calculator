#!/usr/bin/env bash
set -e
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APP_DIR="$HOME/.local/share/tcs-scientific-calculator-always-on-top"
BIN_DIR="$HOME/.local/bin"
DESKTOP_DIR="$HOME/.local/share/applications"

echo "Installing TCS Scientific Calculator (Always on Top) for Ubuntu/Kali..."
mkdir -p "$APP_DIR/assets" "$BIN_DIR" "$DESKTOP_DIR"

cp "$SCRIPT_DIR/app.py" "$APP_DIR/"
cp "$SCRIPT_DIR/calculator_engine.py" "$APP_DIR/"
cp "$SCRIPT_DIR/assets/Sprite.png" "$APP_DIR/assets/"
cp "$SCRIPT_DIR/assets/app-icon.png" "$APP_DIR/assets/"

cat > "$BIN_DIR/tcs-scientific-calculator-always-on-top" <<EOF
#!/usr/bin/env bash
exec python3 "$APP_DIR/app.py" "\$@"
EOF
chmod +x "$BIN_DIR/tcs-scientific-calculator-always-on-top"

cat > "$DESKTOP_DIR/tcs-scientific-calculator-always-on-top.desktop" <<EOF
[Desktop Entry]
Version=1.0
Type=Application
Name=TCS Scientific Calculator (Always on Top)
Comment=Scientific Calculator Always on Top (Ubuntu / Kali Linux Desktop Port)
Exec=$BIN_DIR/tcs-scientific-calculator-always-on-top
Icon=$APP_DIR/assets/app-icon.png
Terminal=false
Categories=Utility;Calculator;Science;
EOF
chmod +x "$DESKTOP_DIR/tcs-scientific-calculator-always-on-top.desktop"

if command -v update-desktop-database >/dev/null 2>&1; then
    update-desktop-database "$DESKTOP_DIR" || true
fi

echo "Done! Launch from your app menu ('TCS Scientific Calculator (Always on Top)') or run: $BIN_DIR/tcs-scientific-calculator-always-on-top"
